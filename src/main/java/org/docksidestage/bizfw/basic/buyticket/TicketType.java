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

import org.docksidestage.bizfw.basic.buyticket.TicketBooth.AllowedEntryTimeType;

/**
 * @author takamiya
 */
public enum TicketType {
    // #1on1: enumは、インスタンスの存在そのものがユニークキー (2026/10/28)
    ONE_DAY(7400, 1, AllowedEntryTimeType.ALL_DAY),
    TWO_DAY(13200, 2, AllowedEntryTimeType.ALL_DAY),
    FOUR_DAY(22400, 4, AllowedEntryTimeType.ALL_DAY),
    NIGHT_ONLY_TWO_DAY(7400, 2, AllowedEntryTimeType.NIGHT);

    private final int price;
    private final int maxEntryCount;
    private final AllowedEntryTimeType allowedEntryTimeType;

    TicketType(int price, int maxEntryCount, AllowedEntryTimeType allowedEntryTimeType) {
        this.price = price;
        this.maxEntryCount = maxEntryCount;
        this.allowedEntryTimeType = allowedEntryTimeType;
    }

    public int getPrice() { return price; }

    public int getMaxEntryCount() { return maxEntryCount; }

    public AllowedEntryTimeType getAllowedEntryTimeType() { return allowedEntryTimeType; }
}
