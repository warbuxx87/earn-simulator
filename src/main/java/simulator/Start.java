package simulator;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import simulator.engine.EarnSimulator;
import simulator.service.CoinGeckoService;
import simulator.service.EarnApiService;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class Start {

    public static void main(String[] args) {
        go();
    }

    private static void go() {
        Date startTime = new Date();
        System.out.println("Start time  :" + startTime);

        try {
            CoinGeckoService cgs = new CoinGeckoService();
            EarnApiService eas = new EarnApiService();
            final List<Map<String, String>> trades = eas.getALKTrades();
            final List<Map<String, JsonNode>> poolSizes = eas.getPoolSizes();
            final Map<String, BigDecimal> prices = cgs.getSupportedPrices();
            System.out.println("GOT " + trades.size() + " Earn Verified Trades");
            System.out.println("GOT " + prices.size() + " Prices");
            System.out.println(prices);
            EarnSimulator.simulateEarn(prices, trades, poolSizes);
        } catch (Exception exception) {
            exception.printStackTrace();
        }

        Date endTime = new Date();
        System.out.println("End time    :" + endTime);
        long duration = endTime.getTime() - startTime.getTime();
        System.out.println("Duration(ms):" + duration);
    }

}
