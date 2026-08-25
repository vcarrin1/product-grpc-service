package com.vcarrin87.product.models;

public final class Keys {
    private Keys() {}

    public static String productPk(String productId) {
        return "PRODUCT#" + productId;
    }

    public static String productDetailSk() {
        return "DETAIL";
    }
}
