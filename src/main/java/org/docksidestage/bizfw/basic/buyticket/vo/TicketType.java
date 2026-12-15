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
package org.docksidestage.bizfw.basic.buyticket.vo;

import java.time.LocalTime;

// #1on1: enumはインスタンスの存在そのものが識別子になっている (2026/11/25)
// (つまり、インスタンスのアドレスが識別子になっている)
/**
 * Ticket type definition.
 * @author shohei-inoue-biz
 */
public enum TicketType {

    // ===================================================================================
    //                                                                          Definition
    //                                                                          ==========
    // done inoue MINの意味が、no check (空振り) を表現するってのをコメント欲しい by jflute (2026/11/25)
    // (もしくは、ちゃんとallDayの開始時間の定義もするとか)
    // alldayの開始時間を定義することにした。（9:00開場）
    // #1on1: いいね、nightだけが時間帯という概念を持つわけじゃない (2026/12/15)
    // $ちゃんとやるなら、9とかも定数に
    // 入園時間帯というenumを作るやり方も。
    /** One-day passport available from 9:00 (price: 7400 yen, valid days: 1). */
    ONE_DAY(7400, 1, LocalTime.of(9, 0)),

    /** Two-day passport available from 9:00 (price: 13200 yen, valid days: 2). */
    TWO_DAY(13200, 2, LocalTime.of(9, 0)),

    /** Four-day passport available from 9:00 (price: 22400 yen, valid days: 4). */
    FOUR_DAY(22400, 4, LocalTime.of(9, 0)),

    /** Night-only two-day passport available from 17:00 (price: 7400 yen, valid days: 2). */
    NIGHT_ONLY_TWO_DAY(7400, 2, LocalTime.of(17, 0));

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    private final int displayPrice;
    private final int validDays;
    private final LocalTime availableFrom;

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    TicketType(int displayPrice, int validDays, LocalTime availableFrom) {
        this.displayPrice = displayPrice;
        this.validDays = validDays;
        this.availableFrom = availableFrom;
    }

    // ===================================================================================
    //                                                                           Condition
    //                                                                           =========
    /**
     * Assert in-park condition specific to the ticket type.
     * @param currentTime The current time when entering the park. (NotNull)
     * @throws IllegalStateException When the current time is before available time.
     */
    public void assertInParkCondition(LocalTime currentTime) {
        if (currentTime.isBefore(availableFrom)) {
            throw new IllegalStateException("Cannot in-park before available time: ticketType=" + this + ", availableFrom=" + availableFrom
                    + ", currentTime=" + currentTime);
        }
    }

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    /**
     * Get the display price of this ticket type.
     * @return The display price in yen.
     */
    public int getDisplayPrice() {
        return displayPrice;
    }

    // #1on1: いいね、int の有効範囲をJavaDocに書いてる (1 or more) の好き (2026/11/25)
    /**
     * Get the number of valid days for this ticket type.
     * @return The valid days (1 or more).
     */
    public int getValidDays() {
        return validDays;
    }

    /**
     * Get the earliest time of day when park entry is allowed.
     * @return The available start time. (NotNull)
     */
    public LocalTime getAvailableFrom() {
        return availableFrom;
    }
}
