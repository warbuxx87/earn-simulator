package simulator.model;

import java.math.BigDecimal;

public class Market {

    public String coin = "";
    public int numDeposits = 0;
    public int numWithdrawals = 0;
    public int numBorrows = 0;
    public int numRepays = 0;
    public BigDecimal poolSize;
    public BigDecimal totalDeposits = BigDecimal.ZERO;
    public BigDecimal totalWithdrawals = BigDecimal.ZERO;
    public BigDecimal netDeposits = BigDecimal.ZERO;
    public BigDecimal totalBorrows = BigDecimal.ZERO;
    public BigDecimal totalRepays = BigDecimal.ZERO;
    public BigDecimal netBorrows = BigDecimal.ZERO;

    public Market(String inCoin) {
        coin = inCoin;
    }

    public Market() {
    }

}
