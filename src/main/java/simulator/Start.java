package simulator;

import java.math.BigDecimal;
import simulator.service.CoinGeckoService;
import java.util.Date;
import java.util.Map;
import static simulator.conf.Constants.supportedCoinNames;
import simulator.engine.EarnSimulator;

public class Start {

    public static void main(String[] args) {
        go();
    }

    private static void go() {
        Date startTime = new Date();
        System.out.println("Start time  :" + startTime);

        try {

            final Map<String, BigDecimal> prices = new CoinGeckoService().getSupportedPrices(supportedCoinNames);
            System.out.println("GOT " + prices.size() + " Prices");
            System.out.println(prices);
//
//            // get profit
            EarnSimulator.getProfit(prices);
            // analyze Loans
//            LoanAnalyzer.analyzeLoans();

        } catch (Exception exception) {
            exception.printStackTrace();
        }

        Date endTime = new Date();
        System.out.println("End time    :" + endTime);
        long duration = endTime.getTime() - startTime.getTime();
        System.out.println("Duration(ms):" + duration);
    }

}
