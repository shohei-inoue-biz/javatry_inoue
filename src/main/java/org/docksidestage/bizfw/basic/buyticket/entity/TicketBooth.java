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
package org.docksidestage.bizfw.basic.buyticket.entity;

import java.util.EnumMap;
import java.util.Map;

import org.docksidestage.bizfw.basic.buyticket.exception.TicketSoldOutException;
import org.docksidestage.bizfw.basic.buyticket.vo.TicketType;

/**
 * @author jflute
 * @author shohei-inoue-biz
 */
public class TicketBooth {

    // ===================================================================================
    //                                                                          Definition
    //                                                                          ==========
    private static final int DEFAULT_QUANTITY = 10;

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    private final Map<TicketType, Integer> quantityMap = new EnumMap<>(TicketType.class);
    private Integer salesProceeds; // null allowed: until first purchase

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    public TicketBooth() {
        for (TicketType type : TicketType.values()) {
            quantityMap.put(type, DEFAULT_QUANTITY);
        }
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

    // done twoDayにもJavaDocコメントをお願いします (日本語でOK) by jflute (2026/10/06)
    // こんな感じで良いですか？ ↓
    // #1on1: Good, publicメソッドは特にコメントの費用対効果が高い (2026/10/22)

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

    // #1on1: 売上関連の処理がまとまってるのGood (2026/10/22)
    // 行数関係なく業務のまとまりでメソッド化して切り出すの好きです。
    // メソッドがコメントの代わりにもなる。
    // #1on1: recordSale()で在庫減らしも入れるか？ (2026/11/25)
    // $分けたかったかも？Repositoryのイメージではある
    // 「売上更新」と「在庫減らし」の二つの業務。
    // Repositoryイメージとして、まあ二つのメソッドに分けるで良いかも。
    // DomainServiceっぽいリポジトリ話。Repositoryが代わりになっちゃうケースもあるかも。
    //
    // 一方で、TicketBoothはentityなので、やはり二つの業務の合わせた名前のメソッドでいいかも。
    // recordSale()よりも逆にprocessSale()みたいに曖昧にしちゃったほうが誤解が少ないかも。
    public void recordSale(TicketType ticketType) {
        // #1on1: いいね、流れがメソッド名の順序箇条書きでわかるのでありがたい (2026/12/15)
        // こういう風に、流れと詳細を分離するやり方、読み手にとっては負荷が少ない。
        assertTicketTypeRequired(ticketType);
        assertTicketAvailable(ticketType);
        addSalesProceeds(ticketType.getDisplayPrice());
        decreaseQuantity(ticketType);
    }

    private void assertTicketTypeRequired(TicketType ticketType) {
        if (ticketType == null) {
            throw new IllegalArgumentException("ticketType is required");
        }
    }

    private void assertTicketAvailable(TicketType ticketType) {
        if (quantityMap.get(ticketType) <= 0) {
            throw new TicketSoldOutException("Sold out: ticketType=" + ticketType);
        }
    }

    private void addSalesProceeds(int price) {
        if (salesProceeds != null) {
            salesProceeds += price;
        } else {
            salesProceeds = price;
        }
    }

    private void decreaseQuantity(TicketType ticketType) {
        quantityMap.put(ticketType, quantityMap.get(ticketType) - 1);
    }

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    /**
     * Get the remaining quantity of the specified ticket type in this booth.
     * @param ticketType The type of ticket. (NotNull)
     * @return The remaining ticket quantity (0 or more).
     */
    public int getQuantity(TicketType ticketType) {
        assertTicketTypeRequired(ticketType);
        return quantityMap.get(ticketType);
    }

    /**
     * Get the total sales proceeds in this booth.
     * @return The sales proceeds in yen, or {@code null} if no tickets have been sold yet.
     */
    public Integer getSalesProceeds() {
        return salesProceeds;
    }
}
