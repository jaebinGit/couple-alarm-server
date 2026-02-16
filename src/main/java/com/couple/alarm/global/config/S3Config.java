package com.couple.alarm.global.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.type.AnnotatedTypeMetadata;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@Slf4j
@Configuration
@Conditional(S3Config.S3CredentialsCondition.class)
public class S3Config {

    @Bean
    public S3Client s3Client(S3Properties s3Properties) {
        return S3Client.builder()
                .region(Region.of(s3Properties.getRegion()))
                .credentialsProvider(credentialsProvider(s3Properties))
                .build();
    }

    @Bean
    public S3Presigner s3Presigner(S3Properties s3Properties) {
        return S3Presigner.builder()
                .region(Region.of(s3Properties.getRegion()))
                .credentialsProvider(credentialsProvider(s3Properties))
                .build();
    }

    private StaticCredentialsProvider credentialsProvider(S3Properties props) {
        return StaticCredentialsProvider.create(
                AwsBasicCredentials.create(
                        props.getCredentials().getAccessKey(),
                        props.getCredentials().getSecretKey()
                )
        );
    }

    static class S3CredentialsCondition implements Condition {
        @Override
        public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
            String accessKey = context.getEnvironment().getProperty("cloud.aws.credentials.access-key");
            boolean result = accessKey != null && !accessKey.isBlank();
            if (!result) {
                log.info("AWS S3 credentials not configured. S3 features disabled.");
            }
            return result;
        }
    }
}
