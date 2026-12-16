package com.deiwmonsalve.franchisecatalog.infrastructure.web.id;

import java.util.UUID;

public final class ResourceIdCodec {
    public static final String FRANCHISE_ID_PREFIX = "FR_";
    public static final String BRANCH_ID_PREFIX = "BR_";
    public static final String PRODUCT_ID_PREFIX = "PR_";

    public static String encodeFranchiseId(UUID id) {
        return FRANCHISE_ID_PREFIX + id;
    }

    public static String encodeBranchId(UUID id) {
        return BRANCH_ID_PREFIX + id;
    }

    public static String encodeProductId(UUID id) {
        return PRODUCT_ID_PREFIX + id;
    }

    public static UUID decodeFranchiseId(String encodedId) {
        return decode(encodedId, FRANCHISE_ID_PREFIX, "franchise");
    }

    public static UUID decodeBranchId(String encodedId) {
        return decode(encodedId, BRANCH_ID_PREFIX, "branch");
    }

    public static UUID decodeProductId(String encodedId) {
        return decode(encodedId, PRODUCT_ID_PREFIX, "product");
    }

    private static UUID decode(String encodedId, String expectedPrefix, String resourceName) {
        if (encodedId == null || !encodedId.startsWith(expectedPrefix)) {
            throw new IllegalArgumentException(
                    "Invalid " + resourceName + " id format. Expected prefix: " + expectedPrefix);
        }
        String uuidPart = encodedId.substring(expectedPrefix.length());
        try {
            return UUID.fromString(uuidPart);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid " + resourceName + " id format. UUID part is not valid: " + uuidPart, e);
        }
    }
}
