package simulator.engine;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import static simulator.conf.Constants.DIVIDER;
import static simulator.engine.EarnSimulator.LINE_ITEM_FORMAT;
import static simulator.engine.EarnSimulator.TITLES;
import static simulator.engine.EarnSimulator.TITLES_FORMAT;
import simulator.service.EarnApiService;

public class LoanAnalyzer {

    static EarnApiService eas = new EarnApiService();

    static {
        TITLES_FORMAT = "%5s %20s %20s %20s %20s %20s";
        LINE_ITEM_FORMAT = "%5s %20s %20f %20f %20f %20f";
        String[] titles = {
            "Number",
            "Address",
            "totalBorrowUSD",
            "totalSupplyUSD",
            "collateralRate",
            "shortfallUSD"};
        TITLES = titles;
    }

    public static void analyzeLoans() throws Exception {
        final List<Map<String, JsonNode>> accounts = eas.getAccounts();
        System.out.println(DIVIDER);
        BigDecimal grandTotalBorrowUSD = BigDecimal.ZERO;
        for (Map<String, JsonNode> account : accounts) {
            final String address = account.get("address").textValue();
            final Iterator<JsonNode> supplyElements = account.get("supply").elements();
            final Iterator<JsonNode> borrowElements = account.get("borrow").elements();

            final BigDecimal totalBorrowUSD = BigDecimal.valueOf(account.get("totalBorrowUSD").asDouble());
            final BigDecimal totalSupplyUSD = BigDecimal.valueOf(account.get("totalSupplyUSD").asDouble());
            final BigDecimal shortfallUSD = BigDecimal.valueOf(account.get("shortfallUSD").asDouble());
            final BigDecimal collateralRate = BigDecimal.valueOf(account.get("collateralRate").asDouble());
            if (totalBorrowUSD.compareTo(BigDecimal.ZERO) == 1) {
                System.out.println(address.substring(0, 20));
                System.out.println("totalBorrowUSD:" + totalBorrowUSD);
                System.out.println("totalSupplyUSD:" + totalSupplyUSD);
                System.out.println("collateralRate:" + collateralRate);
                System.out.println("shortfallUSD:" + shortfallUSD);
                System.out.println("supply");
                while (supplyElements.hasNext()) {
                    final JsonNode supply = supplyElements.next();
                    final String symbol = supply.get("symbol").textValue();
                    final BigDecimal amountToken = BigDecimal.valueOf(supply.get("amountToken").asDouble());
                    final BigDecimal valueUSD = BigDecimal.valueOf(supply.get("valueUSD").asDouble());
                    System.out.println(String.format("%20s %20s %20s",
                            symbol,
                            amountToken,
                            valueUSD
                    ));
                }
                System.out.println("borrow");
                while (borrowElements.hasNext()) {
                    final JsonNode borrow = borrowElements.next();
                    final String symbol = borrow.get("symbol").textValue();
                    final BigDecimal amountToken = BigDecimal.valueOf(borrow.get("amountToken").asDouble());
                    final BigDecimal valueUSD = BigDecimal.valueOf(borrow.get("valueUSD").asDouble());
                    System.out.println(String.format("%20s %20s %20s",
                            symbol,
                            amountToken,
                            valueUSD
                    ));
                }
                System.out.println(DIVIDER);
            }
            grandTotalBorrowUSD = grandTotalBorrowUSD.add(totalBorrowUSD);
        }
        System.out.println("Total Borrows: " + grandTotalBorrowUSD);
    }

}
