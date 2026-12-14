/*
 * Copyright 2019-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language
 * governing permissions and limitations under the License.
 */
package org.docksidestage.bizfw.basic.buyticket.application;

import org.docksidestage.bizfw.basic.buyticket.entity.Ticket;
import org.docksidestage.bizfw.basic.buyticket.entity.TicketBooth;
import org.docksidestage.bizfw.basic.buyticket.service.TicketBoothDomainService;
import org.docksidestage.bizfw.basic.buyticket.vo.TicketBuyResult;
import org.docksidestage.bizfw.basic.buyticket.vo.TicketType;

// #1on1: application service に近い？ (2026/11/25)
// $Facadeって名前にしたくなかったけど...
// まあ、Facadeも悪くない。よく使う言葉ではあるし、今webの世界と限ったわけじゃないし。
/**
 * Facade providing convenient passport purchase methods for each ticket type.
 * @author shohei-inoue-biz
 */
public class TicketBoothFacade {

    private final TicketBooth ticketBooth;
    private final TicketBoothDomainService boothDomainService;

    public TicketBoothFacade() {
        this.ticketBooth = new TicketBooth();
        this.boothDomainService = new TicketBoothDomainService();
    }

    // TODO inoue Facadeこそpublicメソッドにコメントが欲しい by jflute (2026/11/25)

    public Ticket buyOneDayPassport(Integer handedMoney) {
        return boothDomainService.buyPassport(ticketBooth, handedMoney, TicketType.ONE_DAY).getTicket();
    }

    public TicketBuyResult buyTwoDayPassport(Integer handedMoney) {
        return boothDomainService.buyPassport(ticketBooth, handedMoney, TicketType.TWO_DAY);
    }

    public TicketBuyResult buyFourDayPassport(Integer handedMoney) {
        return boothDomainService.buyPassport(ticketBooth, handedMoney, TicketType.FOUR_DAY);
    }

    public TicketBuyResult buyNightOnlyTwoDayPassport(Integer handedMoney) {
        return boothDomainService.buyPassport(ticketBooth, handedMoney, TicketType.NIGHT_ONLY_TWO_DAY);
    }

    public int getQuantity(TicketType ticketType) {
        return ticketBooth.getQuantity(ticketType);
    }

    public Integer getSalesProceeds() {
        return ticketBooth.getSalesProceeds();
    }
}
