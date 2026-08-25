package com.vcarrin87.product.grpc;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.vcarrin87.product.models.ProductItemModel;
import com.vcarrin87.product.service.ProductService;
import com.vcarrin87.grpc.contracts.product.DeleteProductRequest;
import com.vcarrin87.grpc.contracts.product.DeleteProductResponse;
import com.vcarrin87.grpc.contracts.product.GetProductRequest;
import com.vcarrin87.grpc.contracts.product.GetProductResponse;
import com.vcarrin87.grpc.contracts.product.ListAllProductsRequest;
import com.vcarrin87.grpc.contracts.product.ListAllProductsResponse;
import com.vcarrin87.grpc.contracts.product.ListProductsRequest;
import com.vcarrin87.grpc.contracts.product.ListProductsResponse;
import com.vcarrin87.grpc.contracts.product.Product;
import com.vcarrin87.grpc.contracts.product.ProductServiceGrpc;
import com.vcarrin87.grpc.contracts.product.UpsertProductRequest;
import com.vcarrin87.grpc.contracts.product.UpsertProductResponse;

import io.grpc.stub.StreamObserver;

@Component
public class ProductGrpcEndpoint extends ProductServiceGrpc.ProductServiceImplBase {

    private final ProductService productService;

    public ProductGrpcEndpoint(ProductService productService) {
        this.productService = productService;
    }

    @Override
    public void getProduct(GetProductRequest request, StreamObserver<GetProductResponse> responseObserver) {
        ProductItemModel product = productService.getProductById(UUID.fromString(request.getProductId()));
        GetProductResponse response = product == null
                ? GetProductResponse.newBuilder().build()
                : GetProductResponse.newBuilder().setProduct(toProto(product)).build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void listProducts(ListProductsRequest request, StreamObserver<ListProductsResponse> responseObserver) {
        ListProductsResponse.Builder builder = ListProductsResponse.newBuilder();
        productService.getProductsByIds(request.getProductIdsList().stream().map(UUID::fromString).toList())
                .forEach(item -> builder.addProducts(toProto(item)));
        responseObserver.onNext(builder.build());
        responseObserver.onCompleted();
    }

    @Override
    public void listAllProducts(ListAllProductsRequest request, StreamObserver<ListAllProductsResponse> responseObserver) {
        ListAllProductsResponse.Builder builder = ListAllProductsResponse.newBuilder();
        productService.getAllProducts().forEach(item -> builder.addProducts(toProto(item)));
        responseObserver.onNext(builder.build());
        responseObserver.onCompleted();
    }

    @Override
    public void upsertProduct(UpsertProductRequest request, StreamObserver<UpsertProductResponse> responseObserver) {
        ProductItemModel created = productService.upsertProduct(fromProto(request.getProduct()));
        responseObserver.onNext(UpsertProductResponse.newBuilder().setProduct(toProto(created)).build());
        responseObserver.onCompleted();
    }

    @Override
    public void deleteProduct(DeleteProductRequest request, StreamObserver<DeleteProductResponse> responseObserver) {
        boolean deleted = productService.deleteProduct(UUID.fromString(request.getProductId()));
        responseObserver.onNext(DeleteProductResponse.newBuilder().setDeleted(deleted).build());
        responseObserver.onCompleted();
    }

    private static Product toProto(ProductItemModel item) {
        Product.Builder builder = Product.newBuilder()
                .setProductId(item.getProductId().toString())
                .setName(defaultString(item.getName()))
                .setDescription(defaultString(item.getDescription()));
        if (item.getPrice() != null) {
            builder.setPrice(item.getPrice().doubleValue());
        }
        return builder.build();
    }

    private static ProductItemModel fromProto(Product product) {
        return ProductItemModel.builder()
                .productId(product.getProductId().isBlank() ? null : UUID.fromString(product.getProductId()))
                .name(product.getName())
                .description(product.getDescription())
                .price(BigDecimal.valueOf(product.getPrice()))
                .build();
    }

    private static String defaultString(String value) {
        return value == null ? "" : value;
    }
}