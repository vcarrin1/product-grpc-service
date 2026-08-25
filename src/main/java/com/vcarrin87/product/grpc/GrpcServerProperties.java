package com.vcarrin87.product.grpc;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "grpc.server")
public record GrpcServerProperties(int port) {
}
