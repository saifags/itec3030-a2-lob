package ca.yorku.cmg.lob.stockexchange.tradingagent;

import ca.yorku.cmg.lob.stockexchange.StockExchange;
import ca.yorku.cmg.lob.stockexchange.events.Event;
import ca.yorku.cmg.lob.stockexchange.events.NewsBoard;
import ca.yorku.cmg.lob.trader.Trader;

/**
 * An trading agent that receives news and reacts by submitting ask or bid orders.
 */
public abstract class TradingAgent {
	protected Trader t;
	protected StockExchange exc;
	protected NewsBoard news;
	
	// --- NEW STRATEGY VARIABLE ---
	protected ITradingStrategy strategy;

	/**
	 * Constructor
	 */
	public TradingAgent(Trader t, StockExchange e, NewsBoard n) {
		this.t=t;
		this.exc = e;
		this.news = n;
	}
	
	// --- NEW SETTER ---
	public void setStrategy(ITradingStrategy strategy) {
		this.strategy = strategy;
	}

	public void timeAdvancedTo(long time) {
		pollForEvents(time);
	}

	private void examineEvent(Event e) {
		int positionInSecurity = exc.getAccounts().getTraderAccount(t).getPosition(e.getSecrity().getTicker());
		if (positionInSecurity > 0) {
			actOnEvent(e,positionInSecurity,exc.getPrice(e.getSecrity().getTicker()));
		}
	}

	private void pollForEvents(long time) {
		Event e = news.getEventAt(time);
		if (e!=null) {
			examineEvent(e);
		}
	}
	
	/**
	 * Act in response to a news Event by delegating to the strategy.
	 */
	protected void actOnEvent(Event e, int pos, int price) {
		if (this.strategy != null) {
			strategy.actOnEvent(e, pos, price);
		}
	}
}