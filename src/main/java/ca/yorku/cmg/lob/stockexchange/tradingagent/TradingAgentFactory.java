package ca.yorku.cmg.lob.stockexchange.tradingagent;

import ca.yorku.cmg.lob.stockexchange.StockExchange;
import ca.yorku.cmg.lob.stockexchange.events.NewsBoard;
import ca.yorku.cmg.lob.trader.Trader;

public class TradingAgentFactory extends AbstractTradingAgentFactory {

    @Override
    public TradingAgent createAgent(String type, String style, Trader t, StockExchange e, NewsBoard n) {
        TradingAgent agent = null;
        ITradingStrategy strategy = null;

        // 1. Create the appropriate Agent
        if ("Institutional".equals(type)) {
            agent = new TradingAgentInstitutional(t, e, n);
        } else if ("Retail".equals(type)) {
            agent = new TradingAgentRetail(t, e, n);
        }

        // 2. Create the appropriate Strategy
        if ("Aggressive".equals(style)) {
            strategy = new AggressiveStrategy(t, e);
        } else if ("Conservative".equals(style)) {
            strategy = new ConservativeStrategy(t, e);
        }

        // 3. Link them together
        if (agent != null && strategy != null) {
            agent.setStrategy(strategy);
        }

        return agent;
    }
}