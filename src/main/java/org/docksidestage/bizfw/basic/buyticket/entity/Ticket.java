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

import java.time.LocalTime;

import org.docksidestage.bizfw.basic.buyticket.vo.TicketType;

// TODO inoue javadoc, author追加お願い by jflute (2026/11/25)
/**
 * @author jflute
 */
public class Ticket {

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    // done inoue countOfDays, 相対的にはほぼ問題ないけど、単体で見ると、max or 残り日数なのかが曖昧になる by jflute (2026/10/22)
    // 有効日数だからvalidDaysが自然かな
    private final TicketType ticketType;
    private int usedDays; // used days, unavailable when reaching validDays

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    /**
     * Construct a new unused ticket of the specified type.
     * @param ticketType The ticket type defining price, valid days, and entry conditions. (NotNull)
     */
    public Ticket(TicketType ticketType) {
        this.ticketType = ticketType;
    }

    // ===================================================================================
    //                                                                             In Park
    //                                                                             =======

    // done inoue isNightがチケット種別なのか？今の時間帯なのか？ by jflute (2026/11/10)
    // javadoc or 変数名で表現してみましょう。
    // done inoue 今夜かどうか？ってのは、呼び出す人が決めることではない。 by jflute (2026/11/10)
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
     * */
    public void doInPark() {
        if (isAlreadyIn()) {
            throw new IllegalStateException("Already in park by this ticket: ticketType=" + ticketType);
        }
        LocalTime currentTime = getCurrentTime();
        ticketType.assertInParkCondition(currentTime);

        usedDays++;
    }

    // #1on1: いいね。現在日時の差し替え (2026/11/25)
    // LastaFluteのTimeManagerの話。UnitTestでの差し替え。
    /**
     * Get the current time used to evaluate time-based entry restrictions.
     * Subclasses or anonymous test instances may override this method to simulate specific times of day.
     * @return The current local time. (NotNull)
     */
    protected LocalTime getCurrentTime() {
        return LocalTime.now();
    }

    // #1on1: いいね、テンプレートメソッドパターンGood (2026/11/10)
    // SpecialConditionという表現が良い、他にも色々な制約が付けられる。
    // #1on1: 後日談: もうテンプレートメソッドパターンいなくなった(^^ (2026/11/25)
    // もっと良いクラス分けのやり方ができたということで。
    // チケットの種別を継承で表現するのではなく、enumで表現するで問題なかった。
    // (チケットの種別による違いの複雑度に依る、今はenumで十分)

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    /**
     * Get the type of this ticket.
     * @return The ticket type. (NotNull)
     */
    public TicketType getTicketType() {
        return ticketType;
    }

    /**
     * Get the display price printed on this ticket.
     * @return The ticket price in yen (e.g. 7400, 13200).
     */
    public int getDisplayPrice() {
        return ticketType.getDisplayPrice();
    }

    /**
     * Get the total number of days this ticket is valid for.
     * @return The maximum number of usable days (e.g. 1, 2, 4).
     */
    public int getValidDays() {
        return ticketType.getValidDays();
    }

    // #1on1: いいね、互換性のキープもしっかりできてる (2026/10/22)
    // 元々の alreadyIn の解釈と一致している。(元コードの変数のコメントに書いてあった)
    /**
     * Determine whether all valid days of this ticket have been used up. <br>
     * Remains {@code false} until the final day is consumed via {@link #doInPark()}.
     * @return {@code true} if no valid days remain, {@code false} otherwise.
     */
    public boolean isAlreadyIn() {
        return usedDays >= getValidDays();
    }
    // #1on1: alreadyIn という名前を今すぐ直すか？シミュレーション (2026/12/15)
    // $影響範囲広い場合は、そのままにしてIssue切っておく or 分離。
    // $レビューワーによって...
    // $チームによって若干ムード違う...
    //
    // 明らかな微妙な変数名が近くにいた
    // $コミット分けて直しちゃう、差分見ればわかる程度なら
    //
    // リファクタリングIssueが残っちゃう話
    // $リファクタリング大会の設計やってる
    // 鉄の掟にしないと成り立たない話
    //
    // セキュリティのお話と通じる。
    // リファクタリング大会の重要が上がった。
    // (コードを削除したりもリファクタリング...内部改善って捉えれば)
    // 
    // $リファクタリング大会のみんなのイメージ/やりたいことが色々バラバラかも
    // // リファクタリングという行為が好きか？
    // https://jflute.hatenadiary.jp/entry/20220328/loverefactor
    // 好きか？嫌いか？
    // 得意か？不得意か？
    // 実は個人差ある。
    //
    // javatryにつながった。
    // javatryでリファクタリングの経験を一度はして欲しい。
}
