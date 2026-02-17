# Couple Alarm Server

Spring Boot backend server for the Couple Alarm app.

## Local Development

```bash
# Start MySQL
docker-compose up -d mysql

# Run server
./gradlew bootRun
```

## Production Deployment (AWS)

### Prerequisites
- AWS account, domain, and an EC2 instance with Docker installed

### AWS Resource Provisioning Order

#### 1. IAM User
- Console > IAM > Users > Add user: `couple-alarm-deployer`
- Policy: `AmazonS3FullAccess`
- Save Access Key / Secret Key

#### 2. S3 Bucket
- Bucket: `couple-alarm-prod`, Region: `ap-northeast-2`
- Block all public access: ON
- CORS example:
```json
[{"AllowedHeaders":["*"],"AllowedMethods":["GET","PUT"],"AllowedOrigins":["*"],"ExposeHeaders":["ETag"],"MaxAgeSeconds":3600}]
```

#### 3. RDS MySQL
- Engine: MySQL 8.0, Instance: `db.t3.micro`
- DB name: `couple_alarm`, Public access: No
- Security Group: allow `3306` only from EC2 security group

#### 4. EC2
- AMI: Amazon Linux 2023, Type: `t3.small`
- Security Group: SSH(22), HTTP(80), HTTPS(443)

```bash
# Initial EC2 setup
sudo dnf update -y && sudo dnf install -y docker git
sudo systemctl start docker && sudo systemctl enable docker
sudo usermod -aG docker ec2-user

# Docker Compose
sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose
```

#### 5. Route53
- Create hosted zone > A record -> EC2 Elastic IP

#### 6. SSL (Let's Encrypt)
```bash
# Replace domain in nginx.conf
sed -i "s/\${DOMAIN_NAME}/your-domain.com/g" nginx/nginx.conf

# Issue certificate (standalone)
sudo docker run --rm -p 80:80 -v $(pwd)/certbot-etc:/etc/letsencrypt \
  certbot/certbot certonly --standalone -d your-domain.com \
  --email your@email.com --agree-tos --no-eff-email
```

#### 7. Firebase
- Firebase Console > Project Settings > Service Accounts > Generate private key
- Save as `firebase/firebase-service-account.json`

#### 8. JWT Secret
```bash
openssl rand -base64 32  # set this value to JWT_SECRET in .env
```

### Deploy

```bash
git clone <repo-url> ~/couple-alarm-server && cd ~/couple-alarm-server
cp .env.example .env && vi .env  # set real values
# scp firebase-service-account.json to firebase/
docker-compose -f docker-compose.prod.yml up -d --build
curl https://your-domain.com/actuator/health
```

### Connect Flutter App

```bash
flutter run --dart-define=API_BASE_URL=https://your-domain.com
flutter build apk --dart-define=API_BASE_URL=https://your-domain.com
```

### Useful Commands

```bash
docker-compose -f docker-compose.prod.yml ps            # check status
docker-compose -f docker-compose.prod.yml logs -f app  # app logs
docker-compose -f docker-compose.prod.yml restart app   # restart app
docker-compose -f docker-compose.prod.yml up -d --build # rebuild and run
```

## DB Migration (Flyway)

- Flyway is enabled for the `prod` profile.
- Existing production DB is baselined with `version=1` on first startup.
- `V2__drop_unique_constraints_on_couples_users.sql` fixes the couple reconnect unique-index issue.
- Add future schema changes as `V3__*.sql`, `V4__*.sql`, and so on.
- Template: `src/main/resources/db/migration/V3__bugfix_template.sql.example`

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
