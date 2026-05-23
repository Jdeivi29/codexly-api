package com.codexly.module.catalog.record;

import java.util.UUID;

public interface ProductSpecRow {
    UUID getSpecTypeId();
    String getSpecTypeName();
    String getUnit();
    String getSpecOptionValue();
}
