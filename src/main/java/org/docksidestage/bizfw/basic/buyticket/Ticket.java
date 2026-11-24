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

import java.time.LocalTime;

/**
 * @author jflute
 */
public abstract class Ticket {

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    // done inoue countOfDays, 相対的にはほぼ問題ないけど、単体で見ると、max or 残り日数なのかが曖昧になる by jflute (2026/10/22)
    // 有効日数だからvalidDaysが自然かな
    private final int displayPrice; // written on ticket, park guest can watch this
    private final int validDays; // available days for park guest, e.g. 1 or 2
    private int usedDays; // used days, unavailable when reaching validDays

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    public Ticket(int displayPrice, int validDays) {
        this.displayPrice = displayPrice;
        this.validDays = validDays;
    }

    // ===================================================================================
    //                                                                             In Park
    //                                                                             =======

    // TODO done inoue isNightがチケット種別なのか？今の時間帯なのか？ by jflute (2026/11/10)
    // javadoc or 変数名で表現してみましょう。
    // TODO done inoue 今夜かどうか？ってのは、呼び出す人が決めることではない。 by jflute (2026/11/10)
    // (何時から夜なのか？このチケットの夜という定義は提供側が決める)
    // 少なくとも確認する受付の人が夜かどうかを確認するので、
    // 引数ではなく、doInPark()の中で導出してみましょう。
    // そしたらディズニーのナイトパスの時間を見てみよう
    // うわアフターパスだし、平日、休日で変わるじゃん
    // 一旦パターンわけなしで17時決めにしよ
    // 一旦定数で記述して後でリファクタする
    // こうすると時刻基準になるからテスト変えなきゃ

    /**
     * Do in-park with this ticket.
     * @throws IllegalStateException When the ticket is already used up or cannot be used at this time.
     */
    public void doInPark() {
        if (isAlreadyIn()) {
            throw new IllegalStateException("Already in park by this ticket: displayedPrice=" + displayPrice);
        }

        boolean isNight = isCurrentTimeNight();
        assertSpecialCondition(isNight);

        usedDays++;
    }

    /**
     * Determine whether the current time is nighttime (e.g., 17:00 or later).
     * @return true if current time is nighttime, false otherwise.
     */
    protected boolean isCurrentTimeNight() {
        int currentHour = LocalTime.now().getHour();
        return currentHour >= 17;
    }

    // #1on1: いいね、テンプレートメソッドパターンGood (2026/11/10)
    // SpecialConditionという表現が良い、他にも色々な制約が付けられる。
    /**
     * Assert special in-park condition specific to the ticket (implemented by subclass).
     * @param isNight Whether it is nightTime in-park or not.
     * @throws IllegalStateException When the condition is not satisfied.
     */
    protected abstract void assertSpecialCondition(boolean isNight);

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    public int getDisplayPrice() {
        return displayPrice;
    }

    public int getValidDays() {
        return validDays;
    }

    // #1on1: いいね、互換性のキープもしっかりできてる (2026/10/22)
    // 元々の alreadyIn の解釈と一致している。(元コードの変数のコメントに書いてあった)
    public boolean isAlreadyIn() {
        return usedDays >= validDays; // 規定の日数を使い切っていたら true
    }

    public boolean isTwoDay() {
        return validDays == 2;
    }
}
