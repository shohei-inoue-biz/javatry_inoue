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
package org.docksidestage.bizfw.basic.buyticket;

// #1on1: ライセンスヘッダーに企業名を入れる話 (2026/11/10)
// コードを盗まれた時に、もしかしたら証拠になる可能性。

// TODO done inoue authorを追加をお願いします(OSS的な文化として) by jflute (2026/11/10)
// authorの些細なコンセプト、職人がたき的な発想ではあるけど。
// 他のクラスでもあったらauthor見直してみてください。
//
// git履歴つどつど確認するわけじゃない。
// gitの外に持ち出されたときの話も。
// コードファイル上に情報残ってることの意義。
/**
 * @author jflute
 * @author shoehi-inoue-biz
 */
public class TicketBooth {

    // ===================================================================================
    //                                                                          Definition
    //                                                                          ==========
    private static final int MAX_QUANTITY = 10;
    private static final int ONE_DAY_PRICE = 7400; // when 2019/06/15
    private static final int TWO_DAY_PRICE = 13200;
    private static final int FOUR_DAY_PRICE = 22400;
    private static final int NIGHT_ONLY_TWO_DAY_PRICE = 7400;

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    private int quantity = MAX_QUANTITY;
    private Integer salesProceeds; // null allowed: until first purchase

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    public TicketBooth() {
    }

    // ===================================================================================
    //                                                                          Buy Ticket
    //                                                                          ==========
    // you can rewrite comments for your own language by jflute
    // e.g. Japanese
    // /**
    // * 1Dayパスポートを買う、パークゲスト用のメソッド。
    // * @param handedMoney パークゲストから手渡しされたお金(金額) (NotNull, NotMinus)
    // * @throws TicketSoldOutException ブース内のチケットが売り切れだったら
    // * @throws TicketShortMoneyException 買うのに金額が足りなかったら
    // */
    /**
     * Buy one-day passport, method for park guest.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @return The ticket of one-day passport. (NotNull)
     * @throws TicketSoldOutException When ticket in booth is sold out.
     * @throws TicketShortMoneyException When the specified money is short for purchase.
     */
    public Ticket buyOneDayPassport(Integer handedMoney) {
        // #1on1: 厳密にはOneDayとしてchangeやresultは要らないが、コスト掛からない処理なので... (2026/10/22)
        // resultで受け取って必要なものだけ取り出して方式でGood。
        // (changeやresultのコスト次第)
        TicketBuyResult result = doBuyPassport(handedMoney, ONE_DAY_PRICE, 1);
        return result.getTicket();
    }

    // done twoDayにもJavaDocコメントをお願いします (日本語でOK) by jflute (2026/10/06)
    // こんな感じで良いですか？ ↓
    // #1on1: Good, publicメソッドは特にコメントの費用対効果が高い (2026/10/22)
    /**
     * Buy two-day passport, method for park guest.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @return The result of ticket purchase with change. (NotNull)
     * @throws TicketSoldOutException When ticket in booth is sold out.
     * @throws TicketShortMoneyException When the specified money is short for purchase.
     */
    public TicketBuyResult buyTwoDayPassport(Integer handedMoney) {
        return doBuyPassport(handedMoney, TWO_DAY_PRICE, 2);
    }

    //　private void validatePurchase(Integer handedMoney, Integer dayPrice) {
    // #1on1: $checkが納得いかない (2026/10/06)
    // $validationの枠組みなのか？DDDの感覚だと...
    // 業務的なニュアンスで言うと、手渡し金額のチェック、在庫のチェック、と自然。
    // checkはちょっと曖昧な言葉で、具体的にどうチェックしてるか？が表現されない。
    // 表現したくないときはフィットする言葉。
    // もうちょい直接的な表現をしたいとなったら...
    // e.g. assertHandedMoneyEnough();
    //
    // 逆に、checkHandedMoneyShort(); とかは、どっちだと例外が発生する？がわかりにくくて、
    // 避ける傾向にある。(直接的な表現をしようとしてるのに、どっちが正しい業務か曖昧になる)
    //
    // あと、業務的な意味合いで言うと...
    // checkHandedMoney()は単なる入力チェック。 // validateイメージ
    // checkQuantity()はシステム内部の状態のチェック。 // コア処理のイメージ
    //  → ただ、validateでも両方やることはある。
    //
    // assertHandedMoneyEnough(handedMoney, dayPrice);
    // assertTicketAvailable();
    //}
    // #1on1: $他の人たちってjavatryってどういう風に進めてるのかな？ (2026/10/06)
    // step1,2,3,4は基礎、個性は5から。

    /**
     * Buy four-day passport, method for park guest.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @return The result of ticket purchase with change. (NotNull)
     * @throws TicketSoldOutException When ticket in booth is sold out.
     * @throws TicketShortMoneyException When the specified money is short for purchase.
     */
    public TicketBuyResult buyFourDayPassport(Integer handedMoney) {
        return doBuyPassport(handedMoney, FOUR_DAY_PRICE, 4);
    }

    /**
     * Buy night-only two-day passport, method for park guest.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @return The result of ticket purchase with change. (NotNull)
     * @throws TicketSoldOutException When ticket in booth is sold out.
     * @throws TicketShortMoneyException When the specified money is short for purchase.
     */
    public TicketBuyResult buyNightOnlyTwoDayPassport(Integer handedMoney) {
        return doBuyPassport(handedMoney, NIGHT_ONLY_TWO_DAY_PRICE, new NightOnlyTicket(NIGHT_ONLY_TWO_DAY_PRICE, 2));
    }

    private TicketBuyResult doBuyPassport(Integer handedMoney, int dayPrice, int validDays) {
        return doBuyPassport(handedMoney, dayPrice, new AllDayTicket(dayPrice, validDays));
    }

    private TicketBuyResult doBuyPassport(Integer handedMoney, int dayPrice, Ticket ticket) {
        assertHandedMoneyEnough(handedMoney, dayPrice);
        assertTicketAvailable();

        processSales(dayPrice);

        int change = handedMoney - dayPrice;
        return new TicketBuyResult(ticket, change);
    }

    // #1on1: 売上関連の処理がまとまってるのGood (2026/10/22)
    // 行数関係なく業務のまとまりでメソッド化して切り出すの好きです。
    // メソッドがコメントの代わりにもなる。
    private void processSales(int dayPrice) {
        addSalesProceeds(dayPrice);
        --quantity;
    }

    private void addSalesProceeds(Integer dayPrice) {
        if (salesProceeds != null) {
            salesProceeds += dayPrice;
        } else {
            salesProceeds = dayPrice;
        }
    }

    private void assertTicketAvailable() {
        if (quantity <= 0) {
            throw new TicketSoldOutException("Sold out");
        }
    }

    private void assertHandedMoneyEnough(Integer handedMoney, Integer dayPrice) {
        if (handedMoney == null) {
            throw new IllegalArgumentException("handedMoney is required");
        }
        if (handedMoney < dayPrice) {
            throw new TicketShortMoneyException("Short money: " + handedMoney);
        }
    }

    // ===================================================================================
    //                                                                           Exception
    //                                                                            ========
    public static class TicketSoldOutException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public TicketSoldOutException(String msg) {
            super(msg);
        }
    }

    public static class TicketShortMoneyException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public TicketShortMoneyException(String msg) {
            super(msg);
        }
    }

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    public int getQuantity() {
        return quantity;
    }

    public Integer getSalesProceeds() {
        return salesProceeds;
    }
}
