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
package org.docksidestage.javatry.basic;

import java.time.LocalTime;

import org.docksidestage.bizfw.basic.buyticket.application.TicketBoothFacade;
import org.docksidestage.bizfw.basic.buyticket.entity.Ticket;
import org.docksidestage.bizfw.basic.buyticket.entity.TicketBooth;
import org.docksidestage.bizfw.basic.buyticket.exception.TicketException;
import org.docksidestage.bizfw.basic.buyticket.exception.TicketShortMoneyException;
import org.docksidestage.bizfw.basic.buyticket.exception.TicketSoldOutException;
import org.docksidestage.bizfw.basic.buyticket.service.TicketBoothDomainService;
import org.docksidestage.bizfw.basic.buyticket.vo.TicketBuyResult;
import org.docksidestage.bizfw.basic.buyticket.vo.TicketType;
import org.docksidestage.unit.PlainTestCase;

/**
 * The test of class. <br>
 * Operate exercise as javadoc. If it's question style, write your answer before test execution. <br>
 * (javadocの通りにエクササイズを実施。質問形式の場合はテストを実行する前に考えて答えを書いてみましょう) <br>
 * 
 * If ambiguous requirement exists, you can determine specification that seems appropriate. <br>
 * (要件が曖昧なところがあれば、適切だと思われる仕様を決めても良いです)
 * 
 * @author jflute
 * @author shohei-inoue-biz
 */
public class Step05ClassTest extends PlainTestCase {

    // ===================================================================================
    //                                                                          How to Use
    //                                                                          ==========
    /**
     * What string is sea variable at the method end? <br>
     * (メソッド終了時の変数 sea の中身は？)
     */
    public void test_class_howToUse_basic() {
        TicketBoothFacade booth = new TicketBoothFacade();
        booth.buyOneDayPassport(7400);
        int sea = booth.getQuantity(TicketType.ONE_DAY);
        log(sea); // your answer? => 9
    }
    //　チケットの売買処理かな
    // クラス変数をデクリメントするから、max--で9

    /** Same as the previous method question. (前のメソッドの質問と同じ) */
    public void test_class_howToUse_overpay() {
        TicketBoothFacade booth = new TicketBoothFacade();
        booth.buyOneDayPassport(10000);
        Integer sea = booth.getSalesProceeds();
        log(sea); // your answer? => 10000
    }
    // buyOneDayPassportでsalesProceedsに引数を代入
    // getSalesProceedsは取得しているだけ

    /** Same as the previous method question. (前のメソッドの質問と同じ) */
    public void test_class_howToUse_nosales() {
        TicketBoothFacade booth = new TicketBoothFacade();
        Integer sea = booth.getSalesProceeds();
        log(sea); // your answer? => null
    }
    // integerはラッパークラスなのでnull

    /** Same as the previous method question. (前のメソッドの質問と同じ) */
    public void test_class_howToUse_wrongQuantity() {
        Integer sea = doTest_class_ticket_wrongQuantity();
        log(sea); // your answer? => 9
    }

    private Integer doTest_class_ticket_wrongQuantity() {
        TicketBoothFacade booth = new TicketBoothFacade();
        int handedMoney = 7399;
        try {
            booth.buyOneDayPassport(handedMoney);
            fail("always exception but none");
        } catch (TicketShortMoneyException continued) {
            log("Failed to buy one-day passport: money=" + handedMoney, continued);
        }
        return booth.getQuantity(TicketType.ONE_DAY);
    }
    // エラーは出るが持ち金のチェックの前にデクリメントされるため9が返る

    // ===================================================================================
    //                                                                           Let's fix
    //                                                                           =========
    /**
     * Fix the problem of ticket quantity reduction when short money. (Don't forget to fix also previous exercise answers) <br>
     * (お金不足でもチケットが減る問題をクラスを修正して解決しましょう (以前のエクササイズのanswerの修正を忘れずに))
     */
    public void test_class_letsFix_ticketQuantityReduction() {
        Integer sea = doTest_class_ticket_wrongQuantity();
        log(sea); // should be max quantity, visual check here
    }
    // handMoneyがnullの場合のバリデーションチェックを追加
    // デクリメントの位置が会計前にあるため変更

    /**
     * Fix the problem of sales proceeds increased by handed money. (Don't forget to fix also previous exercise answers) <br>
     * (受け取ったお金の分だけ売上が増えていく問題をクラスを修正して解決しましょう (以前のエクササイズのanswerの修正を忘れずに))
     */
    public void test_class_letsFix_salesProceedsIncrease() {
        TicketBoothFacade booth = new TicketBoothFacade();
        booth.buyOneDayPassport(10000);
        Integer sea = booth.getSalesProceeds();
        log(sea); // should be same as one-day price, visual check here
    }
    // そのままhandMoneyを返しているのでsalesProceedにはONE_DAY_PRICEを渡す

    // #1on1: バグの特徴２つ (2026/10/06)
    // o 複数行の流れのバグ: それぞれの行自体は正しく書かれている、前後関係がおかしい
    //   (今回の場合、異常系が発生しないと事象が発生しない)
    //
    // o 単行のロジックのバグ: わりと見つけやすい
    //
    // ↑レビューワーとしての視点として重要。
    // $レビューワーは基本一人
    //
    // レビューワー、メインの人、サブの人、明確にしてるしてない話。
    // 
    // AIもレビュー。
    // $自分の実装の確認に使う。プルリクオープンする前に。
    // $業務のレビューは人間がしっかり。
    //
    // AIの高度な実装レビュー、現場でどこまで対応するか？
    // レビュー工数。ITレビューワー。
    // より良いコードを残すことに時間を使える。 // 本当か？
    //

    /**
     * Make method for buying two-day passport (price is 13200). (which can return change as method return value)
     * (TwoDayPassport (金額は13200) も買うメソッドを作りましょう (戻り値でお釣りをちゃんと返すように))
     */
    public void test_class_letsFix_makeMethod_twoday() {
        // uncomment after making the method
        TicketBoothFacade booth = new TicketBoothFacade();
        int money = 14000;
        TicketBuyResult buyResult = booth.buyTwoDayPassport(money);
        int change = buyResult.getChange();
        Integer sea = booth.getSalesProceeds() + change;
        log(sea); // should be same as money

        // and show two-day passport quantity here
    }
    // 結果としては売り上げをお釣りと足しているからmoneyになれば良い
    // 関数をどうしても役割ごとに分けたくなってしまう
    // なんか微妙な分け方になってしまった
    // 定数たち変えたいし, DAY_PRICEとかもenumとかにしたくなっちゃうな笑

    /**
     * Recycle duplicate logics between one-day and two-day by e.g. private method in class. (And confirm result of both before and after) <br>
     * (OneDayとTwoDayで冗長なロジックがあったら、クラス内のprivateメソッドなどで再利用しましょう (修正前と修正後の実行結果を確認))
     */
    public void test_class_letsFix_refactor_recycle() {
        TicketBoothFacade booth = new TicketBoothFacade();
        booth.buyOneDayPassport(10000);
        log(booth.getQuantity(TicketType.ONE_DAY), booth.getSalesProceeds()); // should be same as before-fix
    }
    // ここでやるんかい笑

    // ===================================================================================
    //                                                                           Challenge
    //                                                                           =========
    /**
     * Now you cannot get ticket if you buy one-day passport, so return Ticket class and do in-park. <br>
     * (OneDayPassportを買ってもチケットをもらえませんでした。戻り値でTicketクラスを戻すようにしてインしましょう)
     */
    public void test_class_moreFix_return_ticket() {
        // uncomment out after modifying the method
        TicketBoothFacade booth = new TicketBoothFacade();
        Ticket oneDayPassport = booth.buyOneDayPassport(10000);
        log(oneDayPassport.getDisplayPrice()); // should be same as one-day price
        log(oneDayPassport.isAlreadyIn()); // should be false
        oneDayPassport.doInPark();
        log(oneDayPassport.isAlreadyIn()); // should be true
    }
    // Ticketクラス自体はあるからimportで追加
    // 戻り値変えるだけでok

    /**
     * Now also you cannot get ticket if two-day passport, so return class that has ticket and change. <br>
     * (TwoDayPassportもチケットをもらえませんでした。チケットとお釣りを戻すクラスを作って戻すようにしましょう)
     */
    public void test_class_moreFix_return_whole() {
        // uncomment after modifying the method
        TicketBoothFacade booth = new TicketBoothFacade();
        int handedMoney = 20000;
        TicketBuyResult buyResult = booth.buyTwoDayPassport(handedMoney);
        Ticket twoDayPassport = buyResult.getTicket();
        int change = buyResult.getChange();
        log(twoDayPassport.getDisplayPrice() + change); // should be same as money
    }
    // class作成。配置はTicketに揃える。粒度的にはTicketと一緒のため。
    // OneDayとTwoDay共通化した方が綺麗だから共通化する
    // validatePurchaseはデッドコードになったがコメントあるのでコメントアウト
    // javadoc直す。oneDayの方もreturnにさっきしたからなおす。

    /**
     * Now you can use only one in spite of two-day passport, so fix Ticket to be able to handle plural days. <br>
     * (TwoDayPassportなのに一回しか利用できません。複数日数に対応できるようにTicketを修正しましょう)
     */
    public void test_class_moreFix_usePluralDays() {
        TicketBoothFacade booth = new TicketBoothFacade();
        TicketBuyResult buyResult = booth.buyTwoDayPassport(20000);
        Ticket twoDayPassport = buyResult.getTicket();

        // 1回目
        log("before 1st: isAlreadyIn=" + twoDayPassport.isAlreadyIn()); // false
        twoDayPassport.doInPark();
        log("after 1st: isAlreadyIn=" + twoDayPassport.isAlreadyIn()); // false（まだ残り1日ある）

        // 2回目
        twoDayPassport.doInPark();
        log("after 2nd: isAlreadyIn=" + twoDayPassport.isAlreadyIn()); // true（2日分使い切った）

        // 3回目（例外が発生することを確認）
        assertException(IllegalStateException.class, () -> {
            twoDayPassport.doInPark();
        });
    }
    // 先にしたからやってしまった。
    // あれ2回目でエラー出た→oneDayとtwoDayで１と２間違えて入れていた。あぶね。

    /**
     * Accurately determine whether type of bought ticket is two-day passport or not by if-statement. (fix Ticket classes if needed) <br>
     * (買ったチケットの種別がTwoDayPassportなのかどうかをif文で正確に判定してみましょう。(必要ならTicketクラスたちを修正))
     */
    public void test_class_moreFix_whetherTicketType() {
        // uncomment when you implement this exercise
        TicketBoothFacade booth = new TicketBoothFacade();
        Ticket oneDayPassport = booth.buyOneDayPassport(10000);
        showTicketIfNeeds(oneDayPassport);
        TicketBuyResult buyResult = booth.buyTwoDayPassport(20000);
        Ticket twoDayPassport = buyResult.getTicket();
        showTicketIfNeeds(twoDayPassport);
    }
    // 気になって結構大規模改修してしまった。Ticketのコンストラクタがドメイン的な情報を網羅していくようになったので良いはず。
    // デグレも潰したはず。潰せていなかったらコンパイルできない

    // uncomment when you implement this exercise
    private void showTicketIfNeeds(Ticket ticket) {
        // done inoue allDayのTwoDayのみを指すのか？日数が2のものを指すのか？ by jflute (2026/11/10)
        // NightOnlyが出てきたときに違うtwoDayが登場してしまった。
        // シンプルな仕様の時代は良かった判定が、仕様追加で曖昧になる。
        // javatry的には「(既存の)allDayのTwoDayのみ」を指すようにしてみましょう。
        // というか、今後チケット種別の軸が増えても、このifを変えなくても良いようにしましょう。
        if (ticket.getTicketType() == TicketType.TWO_DAY) {
            log("two-day passport");
        } else {
            log("other");
        }
    }
    // マジックナンバーもせたくないな
    // ticket側で定数で2を持たせた方が綺麗かも

    // #1on1: $今後のことを考えると現状ちょっと微妙で悩ましい (2026/10/22)
    // done inoue Good Luck 以降で困るはずなので、いったんこのままで進んでもらって後で戻ってきましょう。 by jflute (2026/10/22)

    // ===================================================================================
    //                                                                           Good Luck
    //                                                                           =========
    /**
     * Fix it to be able to buy four-day passport (price is 22400). <br>
     * (FourDayPassport (金額は22400) のチケットも買えるようにしましょう)
     */
    public void test_class_moreFix_wonder_four() {
        // your confirmation code here
        // #1on1: $Facadeをnewして使うってのが少し違和感 (2026/11/25)
        // 全然、Facadeを前面に押し出して利用させるってはあるので悪くはない。
        // (Facadeを使ってね、っていうのを意識させる考え方であれば)
        // 一方で、Facadeの存在を意識させたくないという考え方も。
        // $自分はそう
        // interfaceのIつけるつけない話と通じるかも？
        // 代理人を使って呼び出していることを意識させるかさせないか？
        // させないのであれば、TicketBoothがFacadeの役割になって、
        // entityのTicketBoothは例えばTicketBoothSaleみたいな別独立entityに。
        //
        // 仕組みの変更への耐性は、呼び出しに仕組みを意識させないほうが強いというのはある。
        // (実務だとDIコンテナとか使ってnewは隠蔽すること前提で)
        //
        TicketBoothFacade booth = new TicketBoothFacade();
        TicketBuyResult buyResult = booth.buyFourDayPassport(30000);
        Ticket fourDayPassport = buyResult.getTicket();
        int change = buyResult.getChange();
        log(fourDayPassport.getDisplayPrice() + change); // should be same as handed money (30000)

        // 1回目
        log("before 1st: isAlreadyIn=" + fourDayPassport.isAlreadyIn()); // false
        fourDayPassport.doInPark();
        log("after 1st: isAlreadyIn=" + fourDayPassport.isAlreadyIn()); // false（残り3日）

        // 2回目
        fourDayPassport.doInPark();
        log("after 2nd: isAlreadyIn=" + fourDayPassport.isAlreadyIn()); // false（残り2日）

        // 3回目
        fourDayPassport.doInPark();
        log("after 3rd: isAlreadyIn=" + fourDayPassport.isAlreadyIn()); // false（残り1日）

        // 4回目
        fourDayPassport.doInPark();
        log("after 4th: isAlreadyIn=" + fourDayPassport.isAlreadyIn()); // true（使い切り）

        // 5回目（例外が発生することを確認）
        assertException(IllegalStateException.class, () -> {
            fourDayPassport.doInPark();
        });
    }
    // テストから書く。test_class_moreFix_usePluralDays()と同様に担保できれば良い。
    // コードとしてはbuyTwoDayPassportと同じ形で実現可能。
    // こうなるとまとめたいが、一旦下に寄るだけの場合などもあるので、先にそっちをやる
    //
    // #1on1: テストファースト、実際どこまで徹底できるか？ (2026/11/10)
    // すくなとも業務を理解してないとテストファーストできない。
    // 実装しながら五月雨で業務を理解していくスタイルだと難しい。
    // 事前に業務を理解するに越したことはないけど現実それはけっこう厳しい。
    // なんだかんだ五月雨でオンデマンドで理解していくことで最低限の理解で済ませたりしている。
    //
    // 実装設計というフェーズのお話。実装設計という作業がなくなったわけじゃない。
    // 実装しながら実装設計をするようになった。
    // jflute的にラフスケッチコーディングして形を整えてこれだ！ってなったら本コーディング。
    // なので、テストファーストっていうときに、どこに挟めばテストファーストなのか？
    // 本コーディングの手前でテストは書くことはある。でもこれはテストファーストと呼べない？
    //

    /**
     * Fix it to be able to buy night-only two-day passport (price is 7400), which can be used at only night. <br>
     * (NightOnlyTwoDayPassport (金額は7400) のチケットも買えるようにしましょう。夜しか使えないようにしましょう)
     */
    public void test_class_moreFix_wonder_night() {
        // your confirmation code here
        TicketBoothFacade booth = new TicketBoothFacade();
        int handedMoney = 10000;
        TicketBuyResult buyResult = booth.buyNightOnlyTwoDayPassport(handedMoney);
        Ticket boughtTicket = buyResult.getTicket();
        int change = buyResult.getChange();
        log(boughtTicket.getDisplayPrice() + change); // 10000

        // 17:00前（16:59）に入園しようとしたら例外になること
        Ticket daytimeNightTicket = new Ticket(TicketType.NIGHT_ONLY_TWO_DAY) {
            @Override
            protected LocalTime getCurrentTime() {
                return LocalTime.of(16, 59);
            }
        };
        assertException(IllegalStateException.class, () -> {
            daytimeNightTicket.doInPark(); // 昼間なので例外になる
        });

        // 17:00以降の入園できること
        Ticket nighttimeNightTicket = new Ticket(TicketType.NIGHT_ONLY_TWO_DAY) {
            @Override
            protected LocalTime getCurrentTime() {
                return LocalTime.of(17, 0);
            }
        };

        // ２回入園できること；1回目
        log("before 1st: isAlreadyIn=" + nighttimeNightTicket.isAlreadyIn()); // false
        nighttimeNightTicket.doInPark();
        log("after 1st: isAlreadyIn=" + nighttimeNightTicket.isAlreadyIn()); // false（残り1日）

        // ２回入園できること；2回目
        nighttimeNightTicket.doInPark();
        log("after 2nd: isAlreadyIn=" + nighttimeNightTicket.isAlreadyIn()); // true（2日分消化）

        // 3回目に入園できないこと
        assertException(IllegalStateException.class, () -> {
            nighttimeNightTicket.doInPark();
        });
    }
    // 詰まると言われていたのはこれね
    // ticketクラスの責務を最低限にして基底クラスとして、AllDayTicketクラスとNightOnlyTicketクラスとして継承させる。
    // 基底クラスはabstract, 継承クラスはextendsを使う
    // @Overrideつければコンパイルでミス拾える＋可読性上がるよね
    // TicketからAllDayTicketに一旦リファクタする
    // そしたらdoBuyPassportをまずはAllDayTicketに変更する
    // 次にオーバーライドしてNightOnlyTicket用のdoBuyPassportとAllDayTicket用のdoBuyPassportを作ろう
    // 定数たちの責務ってboothで持つのか？あーでも値段を決めるのは売る側か
    // というかbuyXXPassport系って日付渡しているからわざわざ関数切り出すの違うんだよな
    // buyOneDayPassportが戻り値違うのがいけないから、引数で責務分けてまとめて２つの関数で済むようにしたい。
    // まぁ次リファクタだからその時にやろう
    // 思ったより時間かかったな

    // #1on1: "定数たちの責務ってboothで持つのか？" ここ非常に良い着眼点。 (2026/11/10)
    // これが、"if文で正確に判定してみましょう" のエクササイズとつながる。
    // done inoue 定数たちの責務についてさらに工夫してみましょう by jflute (2026/11/10)
    // doInPark無くしたのもあるけどわざわざ継承する必要なくない？
    // チケット種別作成して金額と利用可能日数と入園時間守ってあげれば良い
    // チケットはチケットの実態としてのドメインを持たせて、チケット種別は種類としてのドメインを持たせる
    // マジックナンバー消せるし、境界もわかりやすくなる

    // ===================================================================================
    //                                                                         Bonus Stage
    //                                                                         ===========
    /**
     * Refactor the code to the best readable code you can think of. <br>
     * (自分の中で思う最高に可読性の高いコードにリファクタリングしてみましょう)
     */
    public void test_class_moreFix_yourRefactoring() {
        TicketBooth booth = new TicketBooth();
        TicketBoothDomainService domainService = new TicketBoothDomainService();

        // 1. 全4券種が購入でき、適切なお釣り・チケット種別になること
        TicketBuyResult oneDayResult = domainService.buyPassport(booth, 10000, TicketType.ONE_DAY);
        assertEquals(2600, oneDayResult.getChange());
        assertEquals(TicketType.ONE_DAY, oneDayResult.getTicket().getTicketType());

        // 境界値（ぴったり）：お釣りが0円になること
        TicketBuyResult twoDayResult = domainService.buyPassport(booth, 13200, TicketType.TWO_DAY);
        assertEquals(0, twoDayResult.getChange());
        assertEquals(TicketType.TWO_DAY, twoDayResult.getTicket().getTicketType());

        TicketBuyResult fourDayResult = domainService.buyPassport(booth, 25000, TicketType.FOUR_DAY);
        assertEquals(2600, fourDayResult.getChange());

        TicketBuyResult nightResult = domainService.buyPassport(booth, 10000, TicketType.NIGHT_ONLY_TWO_DAY);
        assertEquals(2600, nightResult.getChange());

        // 合計売上50400円、各券種の在庫が9枚ずつになること
        assertEquals(Integer.valueOf(50400), booth.getSalesProceeds());
        for (TicketType ticketType : TicketType.values()) {
            assertEquals(9, booth.getQuantity(ticketType));
        }

        // 2. 金額の境界値（1円不足）でドメイン例外がスローされること
        assertException(TicketShortMoneyException.class, () -> {
            domainService.buyPassport(booth, 7399, TicketType.ONE_DAY);
        });
        assertException(TicketException.class, () -> {
            domainService.buyPassport(booth, 13199, TicketType.TWO_DAY);
        });
        // 例外発生後も在庫が9枚のままになること
        assertEquals(9, booth.getQuantity(TicketType.ONE_DAY));
        assertEquals(9, booth.getQuantity(TicketType.TWO_DAY));

        // 3. 在庫の境界値で正しく状態遷移すること
        for (int i = 0; i < 8; i++) {
            domainService.buyPassport(booth, 7400, TicketType.ONE_DAY);
        }
        assertEquals(1, booth.getQuantity(TicketType.ONE_DAY));

        domainService.buyPassport(booth, 7400, TicketType.ONE_DAY);
        assertEquals(0, booth.getQuantity(TicketType.ONE_DAY));
        log("Sold out reached: salesProceeds=" + booth.getSalesProceeds() + ", quantity=" + booth.getQuantity(TicketType.ONE_DAY));

        // 在庫0枚で購入しようとすると売り切れ例外になること
        assertException(TicketSoldOutException.class, () -> {
            domainService.buyPassport(booth, 7400, TicketType.ONE_DAY);
        });
    }
    // doBuy系消したい...笑
    // 一旦他やろ
    // exceptionをdomainExceptionに切り出そう
    // ディレクトリ構成変えよ
    // applicationディレクトリ作ってfacadeで切り出そ。
    // 複雑な処理ではないけど一旦facadeで
    // buyPassportもdomainServiceに切り出すべき
    // ここまでくるとentityがdomainとrepositoryを持つ形になるよね
    // 永続化層ないからいったんこのくらいにしておかないとapiになりすぎてしまう
    // 単体それぞれで書くべきだったか
    // ここのテストって結合テストを書く方が良い？
    // テストちゃんとやるのは時間の関係上後にしよう

    /**
     * Write intelligent JavaDoc comments seriously on the public classes/constructors/methods of the Ticket class. <br>
     * (Ticketクラスのpublicなクラス/コンストラクター/メソッドに、気の利いたJavaDocコメントを本気で書いてみましょう) <br>
     * <br>
     * Seriously → With the intention that the Ticket class (for example) becomes open source and is used by hundreds of people. <br>
     * (本気で → Ticketクラスが(例えば)オープンソースになって何百人の人から利用される想定のつもりで。)
     */
    public void test_class_moreFix_yourSuperJavaDoc() {
        // your confirmation code here
    }

    // done jflute 次回の課題ここから (2026/11/25)
    // ===================================================================================
    //                                                                         Devil Stage
    //                                                                         ===========
    /**
     * If your specification is to share inventory (quantity) between OneDay/TwoDay/...,
     * change the specification to separate inventory for each OneDay/TwoDay/.... <br>
     * (もし、OneDay/TwoDay/...で在庫(quantity)を共有する仕様になってたら、
     * OneDay/TwoDay/...ごとに在庫を分ける仕様に変えてみましょう)
     */
    public void test_class_moreFix_zonedQuantity() {
        TicketBooth booth = new TicketBooth();
        TicketBoothDomainService domainService = new TicketBoothDomainService();

        // 初期在庫は券種ごとに10枚あること
        for (TicketType ticketType : TicketType.values()) {
            assertEquals(10, booth.getQuantity(ticketType));
        }

        // OneDayを10枚買い切ると、OneDayだけ売り切れになること
        for (int i = 0; i < 10; i++) {
            domainService.buyPassport(booth, 7400, TicketType.ONE_DAY);
        }
        assertEquals(0, booth.getQuantity(TicketType.ONE_DAY));
        assertException(TicketSoldOutException.class, () -> {
            domainService.buyPassport(booth, 7400, TicketType.ONE_DAY);
        });

        // 他の券種の在庫は減っておらず、まだ買えること
        assertEquals(10, booth.getQuantity(TicketType.TWO_DAY));
        assertEquals(10, booth.getQuantity(TicketType.FOUR_DAY));
        assertEquals(10, booth.getQuantity(TicketType.NIGHT_ONLY_TWO_DAY));
        domainService.buyPassport(booth, 7400, TicketType.NIGHT_ONLY_TWO_DAY);
        assertEquals(9, booth.getQuantity(TicketType.NIGHT_ONLY_TWO_DAY));
    }
    //　そしたら在庫はデフォルト値で１０枚にしておく
    // 既存のテスト治すのが一番めんどくさい...
    // ちゃんとエラーになるのはいいことだけど笑
    // 共通化できること路は共通化していこ

    // #1on1: UnitTest自体のコードの最適化どうする話 (2026/12/15)
    // 期待値を導出するか？変数に抽出するか？
    // 現場によってブレブレ。可読性と変更耐性のトレードオフ。
    // 変更耐性が、AIによって薄まったところあるかも。

    // AIで出したコードの微調整、微調整自体もAIにやってもらう。
    // 可読性意識はGoodだと思う。
    // 人間のための可読性だけでなく、AIのための可読性という面ではまだまだ重要なかな。
}
