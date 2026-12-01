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

// #1on1: いいね、JavaDoc気合はいってる (2026/12/01)
// TODO takamira javadocのサンプルコードはpreタグで囲ってみましょう by jflute (2026/12/01)
/**
 * パークに入場するためのチケット
 * チケット種別によって、入場できる回数と時間帯が決まる。
 * TicketBuyResult buyResult = booth.buyTwoDayPassport(20000);
 * Ticket ticket = buyResult.getTicket();
 * 入場した回数を状態として持つため、一枚のチケットを一人のゲストが使う
 * @author jflute
 * @author takamiya
 */
public class Ticket {

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    // #1on1: "入場可能な回数", "入場した回数" の横のコメントGood (2026/10/13)
    // "入場可能な回数" という概念、現在の入場可能な回数なのか？そのチケット種別で入れるMAX回数なのか？
    // done takamiya なので、"入場可能な回数" は、もうちょいしっかり固定値な日数であることがわかるような概念名を付けよう by jflute (2026/10/13)
    // #1on1: $ticketType持つようになったので、displayPriceとか持たなくていいかな？ (2026/11/17)
    // 持っちゃいけないわけじゃないけど、持たないのがデフォルト感覚。
    // 強調しておきたい重要人物とかだったら、こっちらで明示的に保持しておくとかあるかも。
    // 何度も使うから、単純に変数切り出しみたいな感じで、持っておくとか。
    // done takamiya 自分の思うがままに調整してみてください。 by jflute (2026/11/17)
    // maxEntryCount, allowedEntryTimeType のフィールドは削除
    // displayPrice はチケットに印字された値段という意味なので残す
    // doInPark() の使い切り判定は isFullyUsed() を再利用
    private final TicketType ticketType;
    private final int displayPrice; // written on ticket, park guest can watch this
    private int entryCount = 0; // 入場した回数

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    // #1on1: いいね、補足ありがたい。し、補足が書けるということはよく理解してる証拠 (2026/12/01)
    // 読み手が自分で思いつかない、自分で読み取れない情報を提供してあげると良い。
    /**
     * チケット種別を指定してチケットを作る
     * 通常はTicketBoothで購入して受け取るので、直接newすることは少ない。
     * @param ticketType このチケットの種別
     */
    public Ticket(TicketType ticketType) {
        this.ticketType = ticketType;
        this.displayPrice = ticketType.getPrice();
    }

    // ===================================================================================
    //                                                                             In Park
    //                                                                             =======
    // done takamiya 引数名、「入園の時間帯」つまり実質「今の時間帯」なので、何かしらそのニュアンスの名前が欲しい by jflute (2026/10/13)
    // done takamiya 修行++: 呼び出し側が時間帯を入れると呼び出し側で細工ができて予期せぬ挙動も許してしまう。 by jflute (2026/10/13)
    // 時間をdoInPark()側で取得できるようにしたが、関数呼び出し側から時間を固定する方法はわからなかった
    // currentTime()に時刻取得を切り出し、テストではオーバーライドして時刻を固定できるようにした。
    // なので、「入園の時間帯」は doInPark() 内で導出して、判定するようにしたいところ。
    // ただ、テストのときは「入園の時間帯」を細工して動作確認したいので、そことトレードオフになっちゃう。
    // そのトレードオフをどうにかして回避したいところだが、難易度が高いので修行++扱い。
    /**
     * このチケットでパークに入場する。入場するたびに入場した回数が1増える
     * @throws IllegalStateException 入場可能な最大回数をすでに使い切っていたら
     * @throws IllegalStateException 入場可能な時間帯の外だったら
     */
    public void doInPark() {
        if (isFullyUsed()) {
            throw new IllegalStateException("Already in park by this ticket: displayPrice=" + displayPrice);
        }
        TicketBooth.AllowedEntryTimeType allowedEntryTimeType = getAllowedEntryTimeType();
        if (!allowedEntryTimeType.isAllowedEntry(currentTime())) {
            // #1on1: いいね、例外メッセージに allowedEntryTime を入れてデバッグ用の情報を出力している (2026/10/13)
            // jfluteだったら、もうentryTimeも両方出しちゃう。(step7とかでも話する予定)
            throw new IllegalStateException("Entry is not allowed at this time=" +
                    allowedEntryTimeType.getStartTime() + "~" + allowedEntryTimeType.getEndTime());
        }
        ++entryCount;
    }

    // #1on1: いい、え使い方 + メソッドの存在意義を伝えている (2026/12/01)
    /**
     * 入場の判定に使う現在時刻を返す。テストなどで時刻を固定したいときはオーバーライドする
     * @return 現在時刻
     */
    protected LocalTime currentTime() {
        return LocalTime.now();
    }

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    /**
     * @return このチケットの種別
     */
    public TicketType getTicketType() {
        return ticketType;
    }

    /**
     * @return チケットに印字されている金額
     */
    public int getDisplayPrice() {
        return displayPrice;
    }

    /**
     * @return 入場可能な最大回数
     */
    public int getMaxEntryCount() {
        return ticketType.getMaxEntryCount();
    }

    /**
     * @return 入場可能な時間帯
     */
    public TicketBooth.AllowedEntryTimeType getAllowedEntryTimeType() {
        return ticketType.getAllowedEntryTimeType();
    }

    // #1on1: isAlreadyIn()はOneDayのみ時代はよかったけど、今は曖昧なので、これでGood (2026/10/28)
    /**
     * 入場可能な最大回数まで入場して、もう使えないかどうかを判定する。
     * @return 使い切っていたら true
     */
    public boolean isFullyUsed() {
        return entryCount == getMaxEntryCount();
    }
}
