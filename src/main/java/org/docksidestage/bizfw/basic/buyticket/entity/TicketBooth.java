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

// #1on1: ライセンスヘッダーに企業名を入れる話 (2026/11/10)
// コードを盗まれた時に、もしかしたら証拠になる可能性。

// TODO done inoue authorを追加をお願いします(OSS的な文化として) by jflute (2026/11/10)
// authorの些細なコンセプト、職人がたき的な発想ではあるけど。
// 他のクラスでもあったらauthor見直してみてください。
//
// git履歴つどつど確認するわけじゃない。
// gitの外に持ち出されたときの話も。
// コードファイル上に情報残ってることの意義。

import org.docksidestage.bizfw.basic.buyticket.vo.TicketBuyResult;
import org.docksidestage.bizfw.basic.buyticket.exception.TicketShortMoneyException;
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
    private static final int MAX_QUANTITY = 10;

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
    public void recordSale(int dayPrice) {
        if (quantity <= 0) {
            throw new TicketSoldOutException("Sold out");
        }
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

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    /**
     * Get the remaining quantity of tickets in this booth.
     * @return The remaining ticket quantity (0 or more).
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Get the total sales proceeds in this booth.
     * @return The sales proceeds in yen, or {@code null} if no tickets have been sold yet.
     */
    public Integer getSalesProceeds() {
        return salesProceeds;
    }
}
