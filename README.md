# Couple Alarm Server

Spring Boot 백엔드 서버 for Couple Alarm 앱.

## Local Development

```bash
# MySQL 시작
docker-compose up -d mysql

# 서버 실행
./gradlew bootRun
```

## Production Deployment (AWS)

### Prerequisites
- AWS 계정, 도메인, Docker 설치된 EC2

### AWS 리소스 생성 순서

#### 1. IAM 사용자
- Console > IAM > Users > Add users: `couple-alarm-deployer`
- Policies: `AmazonS3FullAccess`
- Access Key / Secret Key 저장

#### 2. S3 버킷
- Bucket: `couple-alarm-prod`, Region: `ap-northeast-2`
- Block all public access: ON
- CORS 설정:
```json
[{"AllowedHeaders":["*"],"AllowedMethods":["GET","PUT"],"AllowedOrigins":["*"],"ExposeHeaders":["ETag"],"MaxAgeSeconds":3600}]
```

#### 3. RDS MySQL
- Engine: MySQL 8.0, Instance: `db.t3.micro`
- DB name: `couple_alarm`, Public access: No
- Security Group: EC2 SG에서만 3306 허용

#### 4. EC2
- AMI: Amazon Linux 2023, Type: `t3.small`
- Security Group: SSH(22), HTTP(80), HTTPS(443)

```bash
# EC2 초기 설정
sudo dnf update -y && sudo dnf install -y docker git
sudo systemctl start docker && sudo systemctl enable docker
sudo usermod -aG docker ec2-user

# Docker Compose
sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose
```

#### 5. Route53
- Hosted zone 생성 > A 레코드 -> EC2 Elastic IP

#### 6. SSL (Let's Encrypt)
```bash
# nginx.conf에서 도메인 교체
sed -i "s/\${DOMAIN_NAME}/your-domain.com/g" nginx/nginx.conf

# 인증서 발급 (standalone)
sudo docker run --rm -p 80:80 -v $(pwd)/certbot-etc:/etc/letsencrypt \
  certbot/certbot certonly --standalone -d your-domain.com \
  --email your@email.com --agree-tos --no-eff-email
```

#### 7. Firebase
- Firebase Console > Project Settings > Service Accounts > Generate private key
- `firebase/firebase-service-account.json`으로 저장

#### 8. JWT Secret
```bash
openssl rand -base64 32  # .env의 JWT_SECRET에 설정
```

### Deploy

```bash
git clone <repo-url> ~/couple-alarm-server && cd ~/couple-alarm-server
cp .env.example .env && vi .env  # 실제 값 설정
# scp firebase-service-account.json to firebase/
docker-compose -f docker-compose.prod.yml up -d --build
curl https://your-domain.com/actuator/health
```

### Flutter 앱 연결

```bash
flutter run --dart-define=API_BASE_URL=https://your-domain.com
flutter build apk --dart-define=API_BASE_URL=https://your-domain.com
```

### Useful Commands

```bash
docker-compose -f docker-compose.prod.yml ps          # 상태 확인
docker-compose -f docker-compose.prod.yml logs -f app  # 로그
docker-compose -f docker-compose.prod.yml restart app  # 재시작
docker-compose -f docker-compose.prod.yml up -d --build # 재빌드
```

## Environment Variables

| Variable | Description | Example |
|----------|-------------|---------|
| SPRING_PROFILES_ACTIVE | Spring profile | `prod` |
| SERVER_PORT | Server port | `8080` |
| RDS_HOST | RDS endpoint | `xxx.rds.amazonaws.com` |
| RDS_PORT | RDS port | `3306` |
| RDS_DATABASE | DB name | `couple_alarm` |
| RDS_USERNAME | DB user | `admin` |
| RDS_PASSWORD | DB password | (secure) |
| JWT_SECRET | JWT key | (base64) |
| AWS_ACCESS_KEY | AWS key | `AKIA...` |
| AWS_SECRET_KEY | AWS secret | (secret) |
| AWS_REGION | Region | `ap-northeast-2` |
| S3_BUCKET_NAME | S3 bucket | `couple-alarm-prod` |
| CORS_ALLOWED_ORIGINS | CORS origins | `https://domain.com` |
| DOMAIN_NAME | Domain | `your-domain.com` |
