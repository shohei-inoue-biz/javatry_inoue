package org.docksidestage.bizfw.basic.buyticket.service;

import org.docksidestage.bizfw.basic.buyticket.entity.Ticket;
import org.docksidestage.bizfw.basic.buyticket.entity.TicketBooth;
import org.docksidestage.bizfw.basic.buyticket.exception.TicketShortMoneyException;
import org.docksidestage.bizfw.basic.buyticket.vo.TicketBuyResult;
import org.docksidestage.bizfw.basic.buyticket.vo.TicketType;

/**
 * Domain service orchestrating ticket purchase transactions.
 * @author shohei-inoue-biz
 */
public class TicketBoothDomainService {

    // #1on1: $DomainServiceでbuyが気持ち悪い (2026/11/25)
    // まあ悪くない、こういうパターンもあるけど...
    // e.g. processBuyingPassport, executeBuyingPassport
    // とか内部の部品的な処理だよって名前を付けることはあるかも。
    /**
     * Purchase a passport from the specified ticket booth.
     * @param booth The ticket booth to purchase from. (NotNull)
     * @param handedMoney The money handed over from park guest. (NotNull, NotMinus)
     * @param ticketType The type of ticket to buy. (NotNull)
     * @return The result of ticket purchase with change. (NotNull)
     */
    public TicketBuyResult buyPassport(TicketBooth booth, Integer handedMoney, TicketType ticketType) {
        if (booth == null) {
            throw new IllegalArgumentException("booth is required");
        }
        if (ticketType == null) {
            throw new IllegalArgumentException("ticketType is required");
        }
        int ticketPrice = ticketType.getDisplayPrice();
        assertHandedMoneyEnough(handedMoney, ticketPrice);

        booth.recordSale(ticketPrice);

        Ticket ticket = new Ticket(ticketType);
        int change = handedMoney - ticketPrice;
        return new TicketBuyResult(ticket, change);
    }

    private void assertHandedMoneyEnough(Integer handedMoney, int ticketPrice) {
        if (handedMoney == null) {
            throw new IllegalArgumentException("handedMoney is required");
        }
        if (handedMoney < ticketPrice) {
            throw new TicketShortMoneyException("Short money: " + handedMoney);
        }
    }
}
