package models;

import java.math.BigDecimal;

public class Balances {
    private int balanceId;
    private int houseId;
    private BigDecimal amount;

    public Balances() {}

    public int getBalanceId() { return balanceId; }
    public void setBalanceId(int balanceId) { this.balanceId = balanceId; }
    public int getHouseId() { return houseId; }
    public void setHouseId(int houseId) { this.houseId = houseId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}