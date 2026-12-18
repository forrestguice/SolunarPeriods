// SPDX-License-Identifier: GPL-3.0-or-later
/*
    Copyright (C) 2026 Forrest Guice
    This file is part of SolunarPeriods.

    SolunarPeriods is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version.

    SolunarPeriods is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with SolunarPeriods.  If not, see <http://www.gnu.org/licenses/>.
*/
package com.forrestguice.suntimes.solunar.data;

import android.content.ContentValues;

import com.forrestguice.suntimes.annotation.Nullable;
import com.forrestguice.suntimes.calendar.TemplatePatterns;

/**
 * TemplatePatterns
 */
public enum SolunarTemplatePatterns
{
    pattern_type("%type"),        // period type: "Major", "Minor"
    pattern_rating("%rating"),    // rating text; 1:average, 2:good, 3:better, 4:best
    pattern_note("%note"),
    pattern_stars("%stars"),      // stars (full); ★★☆☆
    pattern_s("%s"),              // stars (short); ★★
    pattern_r("%r"),              // rating number; [1, 4]
    pattern_n("%n"),              // rating total; 4
    pattern_h("%h"),              // period heightened symbol; e.g. "☉" when heightened
    pattern_H("%H"),              // period heightened note; e.g. "☉ sunrise at 7:30 AM"
    ;

    private final String pattern;

    private SolunarTemplatePatterns(String pattern) {
        this.pattern = pattern;
    }

    public String getPattern() {
        return pattern;
    }

    public String toString() {
        return pattern;
    }

    public void put(ContentValues values, String value) {
        if (values != null && pattern != null) {
            values.put(getPattern(), value);
        }
    }

    public static String replaceSubstitutions(@Nullable String pattern, ContentValues values) {
        String pattern0 = TemplatePatterns.replaceSubstitutions(TemplatePatterns.values(), pattern, values);   // default patterns
        return TemplatePatterns.replaceSubstitutions(SolunarTemplatePatterns.values(), pattern0, values);      // plus solunar patterns
    }

}
