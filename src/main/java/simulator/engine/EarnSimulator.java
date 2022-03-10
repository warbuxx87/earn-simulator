package simulator.engine;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import static simulator.conf.Constants.DAI_CONTRACT_ADDRESS;
import static simulator.conf.Constants.DIVIDER;
import static simulator.conf.Constants.TEN_TO_18;
import static simulator.conf.Constants.USDC_CONTRACT_ADDRESS;
import static simulator.conf.Constants.WBTC_CONTRACT_ADDRESS;
import static simulator.conf.Constants.WETH_CONTRACT_ADDRESS;
import simulator.model.Market;
import static simulator.conf.Constants.supportedCoinNames;
import static simulator.conf.Constants.supportedCoins;

public class EarnSimulator {

    public static final boolean DEBUG = false;

    static String TITLES_FORMAT, LINE_ITEM_FORMAT;
    static String[] TITLES;

//    static BigDecimal netDeposits, netBorrows,
    static BigDecimal netDeposits, netBorrows,
            spread, profit, totalOriginationFeesCollected,
            totalSupplyInterest, totalBorrowInterest, totalOriginationFees,
            blockRateBorrow, blockRateSupply,
            simulatedPoolSize,
            previousBlockRateBorrow = BigDecimal.ZERO,
            previousBlockRateSupply = BigDecimal.ZERO;

    static Map<String, BigDecimal> coinPrices;
    static HashMap<String, BigDecimal> supplyPositions = new HashMap<>();
    static HashMap<String, BigDecimal> borrowPositions = new HashMap<>();

    static List<Map<String, String>> transactions, simulatedPoolSizes;
    static Map<String, BigDecimal> actualPoolSizes = new HashMap<>();
    static Market market;

    static {
        TITLES_FORMAT = "%8s %25s %9s %9s %18s %15s %8s %8s %18s %22s %22s";
        LINE_ITEM_FORMAT = "%8s %25s %9s %9s %18f %15s %8s %8s  %18f %22f %22f";
        String[] titles = {
            "Number",
            "Timestamp",
            "Block",
            "Blox",
            "Value",
            "Value USD",
            "Topic",
            "Symbol",
            "PoolSize",
            "InterestOwed",
            "InterestCollected"};
        TITLES = titles;
    }

    public static void simulateEarn(Map<String, BigDecimal> coinPricesIn, List<Map<String, String>> tradesIn, List<Map<String, JsonNode>> poolSizesIn) throws Exception {

        // init
        coinPrices = coinPricesIn; // use same FX for whole sim.
        transactions = tradesIn;
        simulatedPoolSizes = null;
        fetchActualPoolSizes(poolSizesIn);
        BigDecimal totalProfitInUSD = BigDecimal.ZERO; // totalProfit = total of all (4) market's profit

        // for each market, look at all its TXs
        for (String coin : supportedCoins) {
            final BigDecimal marketProfit = processMarket(coin);
            BigDecimal marketProfitInUSD = marketProfit.multiply(coinPrices.get(market.coin));
            totalProfitInUSD = totalProfitInUSD.add(marketProfitInUSD);
        }

        System.out.println(String.format("totalProfit %25f %25f", totalProfitInUSD, totalProfitInUSD));
    }

    private static void fetchActualPoolSizes(List<Map<String, JsonNode>> poolSizesIn) {
        for (Map<String, JsonNode> obj : poolSizesIn) {
            for (Entry<String, JsonNode> jsonNode : obj.entrySet()) {
                final String key = jsonNode.getKey();
                final JsonNode marketStats = jsonNode.getValue();
                switch (key) {
                    case WETH_CONTRACT_ADDRESS -> {
                        final BigDecimal poolSize = new BigDecimal(marketStats.get("balance").textValue());
                        actualPoolSizes.put("ethereum", poolSize);
                    }
                    case USDC_CONTRACT_ADDRESS -> {
                        final BigDecimal poolSize = new BigDecimal(marketStats.get("balance").textValue());
                        actualPoolSizes.put("usd-coin", poolSize);
                    }
                    case DAI_CONTRACT_ADDRESS -> {
                        final BigDecimal poolSize = new BigDecimal(marketStats.get("balance").textValue());
                        actualPoolSizes.put("dai", poolSize);
                    }
                    case WBTC_CONTRACT_ADDRESS -> {
                        final BigDecimal poolSize = new BigDecimal(marketStats.get("balance").textValue());
                        actualPoolSizes.put("bitcoin", poolSize);
                    }
                }
            }
        }
    }

    private static BigDecimal processMarket(String coin) throws NumberFormatException {
        int c = 0;
        int previousBlockNo = 0;
        simulatedPoolSize = BigDecimal.ZERO;
        totalSupplyInterest = BigDecimal.ZERO;
        totalBorrowInterest = BigDecimal.ZERO;
        totalOriginationFees = BigDecimal.ZERO;
        previousBlockRateSupply = BigDecimal.ZERO;
        previousBlockRateBorrow = BigDecimal.ZERO;
        market = new Market(coin);
        supplyPositions = new HashMap<>();
        borrowPositions = new HashMap<>();
        if (DEBUG) {
            printTitles(TITLES_FORMAT);
        }
        for (Map<String, String> transaction : transactions) {
            if (transaction.get("symbol").equals(supportedCoinNames.get(coin))) {
                previousBlockNo = processTransaction(transaction, c, previousBlockNo);
            }
        }
        calculateProfit();
        printMarketSummary();
        return profit;
    }

    private static int processTransaction(Map<String, String> transaction, int c, int previousBlockNo) throws NumberFormatException {
        c++;
        final BigDecimal amount = BigDecimal.valueOf(Double.parseDouble(transaction.get("amount")));

        // each TX affects individuals positions. 
        // supply and borrow interest can only be calculated on individual positions.
        final String account = transaction.get("account");

        int blockNo = Integer.parseInt(transaction.get("blockNumber"));
        int numBlocksSinceLastTrade = (previousBlockNo > 0) ? (blockNo - previousBlockNo) : 0;
        calcluateInterest(transaction, BigDecimal.valueOf(numBlocksSinceLastTrade));

        switch (transaction.get("topic")) {
            case "Deposit" -> {
                if (supplyPositions.get(account) == null) {
                    supplyPositions.put(account, BigDecimal.ZERO);
                }
                supplyPositions.put(account, supplyPositions.get(account).add(amount));
                market.numDeposits++;
                simulatedPoolSize = simulatedPoolSize.add(amount);
            }

            case "Withdraw" -> {
                // There should be no withdrawals without deposits. but here are exceptions ...
                if (transaction.get("txHash").equals("0x7044ea1cc8809189dfa42ef0a1f7d02431d6442b4dcb836873d3977a22f4a20e")) {
                    break; // Zak Hack, once
                }
                if (transaction.get("account").equals("0xc85ef6c29ffa2f9fc5504433a350103e6237adb2")) {
                    break; // Admin Wallet, twice
                }
                final BigDecimal position = supplyPositions.get(account);
                if (position == null) {
                    // others?
                    System.out.println(transaction);
                    System.exit(-998);
                }
                supplyPositions.put(account, position.subtract(amount));
                market.numWithdrawals++;
                simulatedPoolSize = simulatedPoolSize.subtract(amount);
                market.totalWithdrawals = market.totalWithdrawals.add(amount);
            }

            case "Borrow" -> {
                if (borrowPositions.get(account) == null) {
                    borrowPositions.put(account, BigDecimal.ZERO);
                }
                final BigDecimal originationFee = amount.divide(BigDecimal.valueOf(1000));
                totalOriginationFees = totalOriginationFees.add(originationFee);
                borrowPositions.put(account, borrowPositions.get(account).add(amount));
                borrowPositions.put(account, borrowPositions.get(account).add(originationFee));
                market.numBorrows++;
                simulatedPoolSize = simulatedPoolSize.subtract(amount);
                market.totalBorrows = market.totalBorrows.add(amount);
            }

            case "Repay" -> {
                borrowPositions.put(account, borrowPositions.get(account).subtract(amount));
                market.numRepays++;
                simulatedPoolSize = simulatedPoolSize.add(amount);
                market.totalRepays = market.totalRepays.add(amount);
            }
            default -> {
                System.out.println(transaction.get("topic"));
                System.exit(-999);
            }
        }

        if (DEBUG) {
            printLineItem(c, transaction, blockNo, numBlocksSinceLastTrade);
        }
        return blockNo;
    }

    private static void calcluateInterest(Map<String, String> obj, BigDecimal numBlocksSinceLastTrade) {

        if (!previousBlockRateSupply.equals(BigDecimal.ZERO)) { // supply (interest owed)
            for (String account : supplyPositions.keySet()) {
                final BigDecimal supplyPosition = supplyPositions.get(account);
                final BigDecimal supplyInterest = previousBlockRateSupply
                        .multiply(supplyPosition)
                        .multiply(numBlocksSinceLastTrade);
                supplyPositions.put(account, supplyPositions.get(account).add(supplyInterest));
                totalSupplyInterest = totalSupplyInterest.add(supplyInterest);
            }
        }
        if (!previousBlockRateBorrow.equals(BigDecimal.ZERO)) { // borrow (interest earned)
            for (String account : borrowPositions.keySet()) {
                final BigDecimal borrowPosition = borrowPositions.get(account);
                final BigDecimal borrowInterest = previousBlockRateBorrow
                        .multiply(borrowPosition)
                        .multiply(numBlocksSinceLastTrade);
                borrowPositions.put(account, borrowPositions.get(account).add(borrowInterest));
                totalBorrowInterest = totalBorrowInterest.add(borrowInterest);
            }
        }

        blockRateSupply = BigDecimal
                .valueOf(Double.parseDouble(obj.get("blockRateSupply")))
                .divide(BigDecimal.valueOf(TEN_TO_18));
        previousBlockRateSupply = blockRateSupply;
        blockRateBorrow = BigDecimal
                .valueOf(Double.parseDouble(obj.get("blockRateBorrow")))
                .divide(BigDecimal.valueOf(TEN_TO_18));
        previousBlockRateBorrow = blockRateBorrow;
    }

    private static void calculateProfit() {
        spread = totalBorrowInterest.subtract(totalSupplyInterest);
        profit = spread.add(totalOriginationFees);
    }

    private static void printMarketSummary() {
//        BigDecimal netDepositsInUSD = netDeposits.multiply(coinPrices.get(market.coin));
//        BigDecimal netBorrowsInUSD = netBorrows.multiply(coinPrices.get(market.coin));
//        BigDecimal poolSizeInUSD = actualPoolSizes.get(market.coin).multiply(coinPrices.get(market.coin));
//        BigDecimal totalBorrowsInUSD = market.totalBorrows.multiply(coinPrices.get(market.coin));
//        BigDecimal totalRepaysInUSD = market.totalRepays.multiply(coinPrices.get(market.coin));
//        BigDecimal totalWithdrawalsInUSD = market.totalWithdrawals.multiply(coinPrices.get(market.coin));
//        BigDecimal totalDepositsInUSD = market.totalDeposits.multiply(coinPrices.get(market.coin));
        BigDecimal spreadInUSD = totalBorrowInterest.subtract(totalSupplyInterest).multiply(coinPrices.get(market.coin));
        BigDecimal totalOriginationFeesInUSD = totalOriginationFees.multiply(coinPrices.get(market.coin));
        BigDecimal totalSupplyInterestInUSD = totalSupplyInterest.multiply(coinPrices.get(market.coin));
        BigDecimal totalBorrowInterestInUSD = totalBorrowInterest.multiply(coinPrices.get(market.coin));
        BigDecimal profitInUSD = profit.multiply(coinPrices.get(market.coin));
        System.out.println(DIVIDER);
        System.out.println(String.format("coin              %25s ", market.coin));
//        System.out.println(String.format("numDeposits       %25s ", market.numDeposits));
//        System.out.println(String.format("numWithdrawals    %25s ", market.numWithdrawals));
//        System.out.println(String.format("numBorrows        %25s ", market.numBorrows));
//        System.out.println(String.format("numRepays         %25s ", market.numRepays));
//        System.out.println(String.format("totalDeposits     %25f %25f", market.totalDeposits, totalDepositsInUSD));
//        System.out.println(String.format("totalWithdrawals  %25f %25f", market.totalWithdrawals, totalWithdrawalsInUSD));
//        System.out.println(String.format("OnDeposit         %25f %25f", netDeposits, netDepositsInUSD));
//        System.out.println(String.format("totalBorrows      %25f %25f", market.totalBorrows, totalBorrowsInUSD));
//        System.out.println(String.format("totalRepays       %25f %25f", market.totalRepays, totalRepaysInUSD));
//        System.out.println(String.format("OnBorrow          %25f %25f", netBorrows, netBorrowsInUSD));
        System.out.println(String.format("totalOrignFee     %25f %25f", totalOriginationFees, totalOriginationFeesInUSD));
        System.out.println(String.format("SplyInterestInUSD %25f %25f", totalSupplyInterest, totalSupplyInterestInUSD));
        System.out.println(String.format("BrowInterestInUSD %25f %25f", totalBorrowInterest, totalBorrowInterestInUSD));
        System.out.println(String.format("spread            %25f %25f", spread, spreadInUSD));
//        System.out.println(String.format("Pool size         %25f %25f", actualPoolSizes.get(market.coin), poolSizeInUSD));
        System.out.println(String.format("Profit            %25f %25f", profit, profitInUSD));
        System.out.println(DIVIDER);

    }

    private static void printLineItem(int c, Map<String, String> obj, int blockNo, int numBlocksSinceLastTrade) {
        System.out.println(String.format(LINE_ITEM_FORMAT,
                c,
                obj.get("timestamp"),
                blockNo,
                numBlocksSinceLastTrade,
                new BigDecimal(obj.get("amount").toString()),
                obj.get("amountUSD"),
                obj.get("topic"),
                obj.get("symbol"),
                simulatedPoolSize,
                totalSupplyInterest,
                totalBorrowInterest
        ));
    }

    private static void printTitles(final String titlesFormatString) {
        System.out.println(DIVIDER);
        System.out.println(String.format(titlesFormatString, (Object[]) TITLES));
    }

}
