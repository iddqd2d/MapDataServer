package com.location.model.extra;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class FuelPrice {
    private BigDecimal diesel;
    private BigDecimal midgrade;
    private BigDecimal unleaded;
    private BigDecimal propane;
    private BigDecimal blend;
}
