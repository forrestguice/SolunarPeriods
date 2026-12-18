// SPDX-License-Identifier: GPL-3.0-or-later
/*
    Copyright (C) 2020-2023 Forrest Guice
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

import android.content.ContentProvider;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.graphics.Color;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.util.Log;

import com.forrestguice.suntimes.ContextCompat;
import com.forrestguice.suntimes.alarm.AlarmHelper;
import com.forrestguice.suntimes.calendar.CalendarEventTemplateContract;
import com.forrestguice.suntimes.calendar.CalendarHelper;
import com.forrestguice.suntimes.addon.SuntimesInfo;
import com.forrestguice.suntimes.calendar.TemplatePatterns;
import com.forrestguice.suntimes.solunar.AppSettings;
import com.forrestguice.suntimes.solunar.BuildConfig;
import com.forrestguice.suntimes.solunar.ExceptionHandler;
import com.forrestguice.suntimes.solunar.R;
import com.forrestguice.suntimes.solunar.ui.DisplayStrings;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.TimeZone;

import static com.forrestguice.suntimes.calendar.CalendarEventTemplateContract.COLUMN_TEMPLATE_DESCRIPTION;
import static com.forrestguice.suntimes.calendar.CalendarEventTemplateContract.COLUMN_TEMPLATE_LOCATION;
import static com.forrestguice.suntimes.calendar.CalendarEventTemplateContract.COLUMN_TEMPLATE_TITLE;
import static com.forrestguice.suntimes.calendar.CalendarHelper.QUERY_CALENDAR_TEMPLATE_FLAGS;
import static com.forrestguice.suntimes.calendar.CalendarHelper.QUERY_CALENDAR_TEMPLATE_PATTERNS;
import static com.forrestguice.suntimes.calendar.CalendarHelper.QUERY_CALENDAR_TEMPLATE_STRINGS;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.AUTHORITY;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_CALENDAR_NAME;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_CALENDAR_SUMMARY;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_CALENDAR_COLOR;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_CALENDAR_TITLE;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_ALTITUDE;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_CONFIG_APP_VERSION;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_CONFIG_APP_VERSION_CODE;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_LATITUDE;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_LOCATION;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_LONGITUDE;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_CONFIG_PROVIDER_VERSION;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_CONFIG_PROVIDER_VERSION_CODE;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_DATE;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_MOON_ILLUMINATION;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_MOON_PHASE;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_PERIOD_MAJOR_LENGTH;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_PERIOD_MINOR_LENGTH;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_PERIOD_MOONNIGHT;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_PERIOD_MOONNIGHT_OVERLAP;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_PERIOD_MOONNOON;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_PERIOD_MOONNOON_OVERLAP;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_PERIOD_MOONRISE;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_PERIOD_MOONRISE_OVERLAP;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_PERIOD_MOONSET;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_PERIOD_MOONSET_OVERLAP;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_RATING;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_RATING_REASONS;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_SUNRISE;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_SUNSET;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.COLUMN_SOLUNAR_TIMEZONE;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.OVERLAP_NONE;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.OVERLAP_SUNRISE;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.OVERLAP_SUNSET;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.QUERY_CALENDAR_CONTENT;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.QUERY_CALENDAR_CONTENT_PROJECTION;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.QUERY_CALENDAR_INFO;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.QUERY_CALENDAR_INFO_PROJECTION;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.QUERY_SOLUNAR;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.QUERY_SOLUNAR_CONFIG;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.QUERY_SOLUNAR_CONFIG_PROJECTION;
import static com.forrestguice.suntimes.solunar.data.SolunarProviderContract.QUERY_SOLUNAR_PROJECTION;

public class SolunarProvider extends ContentProvider
{
    private static final int URIMATCH_CONFIG = 0;
    private static final int URIMATCH_SOLUNAR = 10;
    private static final int URIMATCH_SOLUNAR_FOR_DATE = 20;
    private static final int URIMATCH_SOLUNAR_FOR_RANGE = 30;
    private static final int URIMATCH_CALENDAR_INFO = 40;
    private static final int URIMATCH_CALENDAR_CONTENT_FOR_RANGE = 50;
    private static final int URIMATCH_CALENDAR_TEMPLATE_STRINGS = 60;
    private static final int URIMATCH_CALENDAR_TEMPLATE_FLAGS = 70;
    private static final int URIMATCH_CALENDAR_TEMPLATE_PATTERNS = 80;

    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);
    static
    {
        uriMatcher.addURI(AUTHORITY, QUERY_SOLUNAR_CONFIG, URIMATCH_CONFIG);
        uriMatcher.addURI(AUTHORITY, QUERY_SOLUNAR, URIMATCH_SOLUNAR);
        uriMatcher.addURI(AUTHORITY, QUERY_SOLUNAR + "/#", URIMATCH_SOLUNAR_FOR_DATE);
        uriMatcher.addURI(AUTHORITY, QUERY_SOLUNAR + "/*", URIMATCH_SOLUNAR_FOR_RANGE);
        uriMatcher.addURI(AUTHORITY, QUERY_CALENDAR_INFO, URIMATCH_CALENDAR_INFO);
        uriMatcher.addURI(AUTHORITY, QUERY_CALENDAR_TEMPLATE_STRINGS, URIMATCH_CALENDAR_TEMPLATE_STRINGS);
        uriMatcher.addURI(AUTHORITY, QUERY_CALENDAR_TEMPLATE_FLAGS, URIMATCH_CALENDAR_TEMPLATE_FLAGS);
        uriMatcher.addURI(AUTHORITY, QUERY_CALENDAR_TEMPLATE_PATTERNS, URIMATCH_CALENDAR_TEMPLATE_PATTERNS);
        uriMatcher.addURI(AUTHORITY, QUERY_CALENDAR_CONTENT + "/*", URIMATCH_CALENDAR_CONTENT_FOR_RANGE);
    }

    public static final String CALENDAR_NAME = "solunarCalendar";

    @Override
    public boolean onCreate()
    {
        Thread.setDefaultUncaughtExceptionHandler(new ExceptionHandler(getContext(), Thread.getDefaultUncaughtExceptionHandler()));
        SuntimesInfo.setSuntimesPackage(BuildConfig.SUNTIMES_APPLICATION_ID);
        SuntimesInfo.setAuthorityRoot(BuildConfig.SUNTIMES_AUTHORITY_ROOT);
        AlarmHelper.setAuthorityRoot(BuildConfig.SUNTIMES_AUTHORITY_ROOT);
        //CalendarHelper.setAuthorityRoot(BuildConfig.SUNTIMESCALENDARS_AUTHORITY_ROOT);
        return true;
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        return null;
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        return null;
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection, @Nullable String[] selectionArgs) {
        return 0;
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection, @Nullable String[] selectionArgs, @Nullable String sortOrder)
    {
        initResources(getContext());

        long[] range;
        Cursor cursor = null;
        int uriMatch = uriMatcher.match(uri);
        switch (uriMatch)
        {
            case URIMATCH_CALENDAR_INFO:
                Log.i(getClass().getSimpleName(), "URIMATCH_CALENDAR_INFO");
                cursor = queryCalendarInfo(uri, projection, selection, selectionArgs, sortOrder);
                break;

            case URIMATCH_CALENDAR_TEMPLATE_STRINGS:
                Log.i(getClass().getSimpleName(), "URIMATCH_CALENDAR_TEMPLATE_STRINGS");
                cursor = queryCalendarTemplateStrings(uri, projection, selection, selectionArgs, sortOrder);
                break;

            case URIMATCH_CALENDAR_TEMPLATE_FLAGS:
                Log.i(getClass().getSimpleName(), "URIMATCH_CALENDAR_TEMPLATE_FLAGS");
                cursor = queryCalendarTemplateFlags(uri, projection, selection, selectionArgs, sortOrder);
                break;

            case URIMATCH_CALENDAR_TEMPLATE_PATTERNS:
                Log.i(getClass().getSimpleName(), "URIMATCH_CALENDAR_TEMPLATE_PATTERNS");
                cursor = queryCalendarTemplatePatterns(uri, projection, selection, selectionArgs, sortOrder);
                break;

            case URIMATCH_CALENDAR_CONTENT_FOR_RANGE:
                Log.i(getClass().getSimpleName(), "URIMATCH_CALENDAR_CONTENT");
                range = parseDateRange(uri.getLastPathSegment());
                cursor = queryCalendarContent(range, uri, projection, selection, selectionArgs, sortOrder);
                break;

            case URIMATCH_CONFIG:
                Log.i(getClass().getSimpleName(), "URIMATCH_CONFIG");
                cursor = querySolunarConfig(uri, projection, selection, selectionArgs, sortOrder);
                break;

            case URIMATCH_SOLUNAR:
                Log.i(getClass().getSimpleName(), "URIMATCH_SOLUNAR");
                long now = Calendar.getInstance().getTimeInMillis();
                cursor = querySolunar(new long[] {now, now}, uri, projection, selection, selectionArgs, sortOrder);
                break;

            case URIMATCH_SOLUNAR_FOR_DATE:
                Log.i(getClass().getSimpleName(), "URIMATCH_SOLUNAR_FOR_DATE");
                long date = ContentUris.parseId(uri);
                cursor = querySolunar(new long[] {date, date}, uri, projection, selection, selectionArgs, sortOrder);
                break;

            case URIMATCH_SOLUNAR_FOR_RANGE:
                Log.i(getClass().getSimpleName(), "URIMATCH_SOLUNAR_FOR_RANGE");
                range = parseDateRange(uri.getLastPathSegment());
                cursor = querySolunar(range, uri, projection, selection, selectionArgs, sortOrder);
                break;

            default:
                Log.e(getClass().getSimpleName(), "Unrecognized URI! " + uri);
                break;
        }
        return cursor;
    }

    /**
     * querySolunar
     */
    public Cursor querySolunar(long[] range, @NonNull Uri uri, @Nullable String[] projection, @Nullable String selection, @Nullable String[] selectionArgs, @Nullable String sortOrder)
    {
        String[] columns = (projection != null ? projection : QUERY_SOLUNAR_PROJECTION);
        MatrixCursor cursor = new MatrixCursor(columns);

        Context context = getContext();
        if (context != null)
        {
            SuntimesInfo config = SuntimesInfo.queryInfo(context);
            double latitude = Double.parseDouble(config.location[1]);
            double longitude = Double.parseDouble(config.location[2]);
            double altitude = Double.parseDouble(config.location[3]);

            TimeZone timezone = AppSettings.fromTimeZoneMode(context, AppSettings.getTimeZoneMode(context), config);
            Calendar day = Calendar.getInstance(timezone);
            Calendar endDay = Calendar.getInstance(timezone);
            day.setTimeInMillis(range[0]);
            endDay.setTimeInMillis(range[1] + 1000);      // +1000ms (make range[1] inclusive)

            SolunarCalculator calculator = new SolunarCalculator();
            do {
                SolunarData data = new SolunarData(day.getTimeInMillis(), config.location[0], latitude, longitude, altitude);
                calculator.calculateData(context, context.getContentResolver(), data, timezone);

                SolunarPeriod period;
                Object[] row = new Object[columns.length];
                for (int i=0; i<columns.length; i++)
                {
                    switch (columns[i])
                    {
                        case COLUMN_SOLUNAR_LOCATION:
                            row[i] = config.location[0];
                            break;

                        case COLUMN_SOLUNAR_LATITUDE:
                            row[i] = Double.parseDouble(config.location[1]);
                            break;

                        case COLUMN_SOLUNAR_LONGITUDE:
                            row[i] = Double.parseDouble(config.location[2]);
                            break;

                        case COLUMN_SOLUNAR_ALTITUDE:
                            row[i] = Double.parseDouble(config.location[3]);
                            break;

                        case COLUMN_SOLUNAR_TIMEZONE:
                            row[i] = timezone.getID();
                            break;

                        case COLUMN_SOLUNAR_PERIOD_MAJOR_LENGTH:
                            row[i] = SolunarCalculator.MAJOR_PERIOD_MILLIS;  // TODO: configurable
                            break;

                        case COLUMN_SOLUNAR_PERIOD_MINOR_LENGTH:
                            row[i] = SolunarCalculator.MINOR_PERIOD_MILLIS;  // TODO: configurable
                            break;

                        case COLUMN_SOLUNAR_SUNRISE:
                            row[i] = data.sunrise;
                            break;
                        case COLUMN_SOLUNAR_SUNSET:
                            row[i] = data.sunset;
                            break;

                        case COLUMN_SOLUNAR_PERIOD_MOONRISE:
                            row[i] = data.moonrise;
                            break;
                        case COLUMN_SOLUNAR_PERIOD_MOONSET:
                            row[i] = data.moonset;
                            break;
                        case COLUMN_SOLUNAR_PERIOD_MOONNOON:
                            row[i] = data.moonnoon;
                            break;
                        case COLUMN_SOLUNAR_PERIOD_MOONNIGHT:
                            row[i] = data.moonnight;
                            break;

                        case COLUMN_SOLUNAR_PERIOD_MOONRISE_OVERLAP:
                            period = new SolunarPeriod(SolunarPeriod.TYPE_MINOR, context.getString(R.string.label_moonrise), data.moonrise, data.moonrise + SolunarCalculator.MINOR_PERIOD_MILLIS, data.sunrise, data.sunset);
                            row[i] = (Integer)(period.occursAtSunrise() ? OVERLAP_SUNRISE : (period.occursAtSunset() ? OVERLAP_SUNSET : OVERLAP_NONE));
                            break;

                        case COLUMN_SOLUNAR_PERIOD_MOONSET_OVERLAP:
                            period = new SolunarPeriod(SolunarPeriod.TYPE_MINOR, context.getString(R.string.label_moonset), data.moonset, data.moonset + SolunarCalculator.MINOR_PERIOD_MILLIS, data.sunrise, data.sunset);
                            row[i] = (Integer)(period.occursAtSunrise() ? OVERLAP_SUNRISE : (period.occursAtSunset() ? OVERLAP_SUNSET : OVERLAP_NONE));
                            break;

                        case COLUMN_SOLUNAR_PERIOD_MOONNOON_OVERLAP:
                            period = new SolunarPeriod(SolunarPeriod.TYPE_MAJOR, context.getString(R.string.label_moonnoon), data.moonnoon, data.moonnoon + SolunarCalculator.MAJOR_PERIOD_MILLIS, data.sunrise, data.sunset);
                            row[i] = (Integer)(period.occursAtSunrise() ? OVERLAP_SUNRISE : (period.occursAtSunset() ? OVERLAP_SUNSET : OVERLAP_NONE));
                            break;

                        case COLUMN_SOLUNAR_PERIOD_MOONNIGHT_OVERLAP:
                            period = new SolunarPeriod(SolunarPeriod.TYPE_MAJOR, context.getString(R.string.label_moonnight), data.moonnight, data.moonnight + SolunarCalculator.MAJOR_PERIOD_MILLIS, data.sunrise, data.sunset);
                            row[i] = (Integer)(period.occursAtSunrise() ? OVERLAP_SUNRISE : (period.occursAtSunset() ? OVERLAP_SUNSET : OVERLAP_NONE));
                            break;

                        case COLUMN_SOLUNAR_MOON_ILLUMINATION:
                            row[i] = data.getMoonIllumination();
                            break;

                        case COLUMN_SOLUNAR_MOON_PHASE:
                            row[i] = data.getMoonPhase();
                            break;

                        case COLUMN_SOLUNAR_RATING:
                            row[i] = data.getRating().getDayRating();
                            break;

                        case COLUMN_SOLUNAR_RATING_REASONS:
                            row[i] = toString(data.getRating().getReasons(), "|");
                            break;

                        case COLUMN_SOLUNAR_DATE:
                            row[i] = day.getTimeInMillis();
                            break;

                        default:
                            row[i] = null;
                            break;
                    }
                }
                cursor.addRow(row);
                day.add(Calendar.DAY_OF_YEAR, 1);
            } while (day.before(endDay));

        } else Log.d("DEBUG", "context is null!");
        return cursor;
    }

    public Cursor queryCalendarInfo(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection, @Nullable String[] selectionArgs, @Nullable String sortOrder)
    {
        String[] columns = (projection != null ? projection : QUERY_CALENDAR_INFO_PROJECTION);
        MatrixCursor cursor = new MatrixCursor(columns);

        Context context = getContext();
        if (context != null)
        {
            Object[] row = new Object[columns.length];
            for (int i=0; i<columns.length; i++)
            {
                switch (columns[i])
                {
                    case COLUMN_CALENDAR_NAME:
                        row[i] = CALENDAR_NAME;
                        break;

                    case COLUMN_CALENDAR_TITLE:
                        row[i] = context.getString(R.string.calendar_solunar_displayName);
                        break;

                    case COLUMN_CALENDAR_SUMMARY:
                        row[i] = context.getString(R.string.calendar_solunar_summary);
                        break;

                    case COLUMN_CALENDAR_COLOR:
                        row[i] = DEF_CALENDAR_COLOR;
                        break;

                    case COLUMN_TEMPLATE_TITLE:
                        row[i] = DEF_TEMPLATE_TITLE;
                        break;

                    case COLUMN_TEMPLATE_DESCRIPTION:
                        row[i] = DEF_TEMPLATE_DESCRIPTION;
                        break;

                    case COLUMN_TEMPLATE_LOCATION:
                        row[i] = DEF_TEMPLATE_LOCATION;
                        break;

                    default:
                        row[i] = null;
                        break;
                }
            }
            cursor.addRow(row);

        } else Log.w(getClass().getSimpleName(), "context is null!");
        return cursor;
    }

    public Cursor queryCalendarTemplateStrings(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection, @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        return CalendarHelper.createTemplateStringsCursor(templateStrings, projection);
    }

    public Cursor queryCalendarTemplateFlags(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection, @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        return CalendarHelper.createTemplateFlagsCursor(DEF_TEMPLATE_FLAGS, templateFlagLabels, projection);
    }

    public Cursor queryCalendarTemplatePatterns(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection, @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        return CalendarHelper.createTemplatePatternsCursor(templatePatterns, templatePatternHelp, projection);
    }

    private HashMap<String, String> moonPhaseDisplay = new HashMap<>();
    private String majorTitle;
    private String minorTitle;
    private String titlePattern;
    private String descPattern;
    private String[] eventLabels = new String[] { "moonrise", "moonset", "lunar noon", "lunar midnight" };
    private String[] templateStrings = new String[]
    {
            "Major", "Minor",                                                  // 0, 1
            "Average", "Good", "Better", "Best",                               // 2, 3, 4, 5
            "moonrise", "moonset", "lunar noon", "lunar midnight",             // 6, 7, 8, 9
            "New Moon", "Waxing Crescent", "First Quarter", "Waxing Gibbous",  // 10, 11, 12, 13
            "Full Moon", "Waning Gibbous", "Third Quarter", "Waning Crescent"  // 14, 15, 16, 17
    };
    private String[] templateFlagLabels = new String[] { "moonrise", "lunar noon", "moonset", "lunar midnight" };
    private final String[] templatePatterns = new String[]
    {
            TemplatePatterns.pattern_event.getPattern(), null,
            SolunarTemplatePatterns.pattern_type.getPattern(), SolunarTemplatePatterns.pattern_rating.getPattern(), SolunarTemplatePatterns.pattern_note.getPattern(),
            SolunarTemplatePatterns.pattern_stars.getPattern(), SolunarTemplatePatterns.pattern_s.getPattern(), SolunarTemplatePatterns.pattern_r.getPattern(),
            SolunarTemplatePatterns.pattern_h.getPattern(), SolunarTemplatePatterns.pattern_H.getPattern(),
            null,
            TemplatePatterns.pattern_illum.getPattern(), TemplatePatterns.pattern_phase.getPattern(), null,
            TemplatePatterns.pattern_loc.getPattern(), TemplatePatterns.pattern_lat.getPattern(), TemplatePatterns.pattern_lon.getPattern(), TemplatePatterns.pattern_lel.getPattern(), null,
            TemplatePatterns.pattern_cal.getPattern(), TemplatePatterns.pattern_summary.getPattern(), TemplatePatterns.pattern_color.getPattern(), TemplatePatterns.pattern_percent.getPattern()
    };
    private String[] templatePatternHelp = new String[]
    {
            "event \t event type (e.g. lunar noon)", null,
            "type \t period type (e.g. major)",
            "rating \t daily rating (e.g. average)",
            "note \t explanation of rating",
            "stars \t rating stars (full)",
            "s \t rating stars (short)",
            "r \t rating number",
            "h \t ☉ indicates heightened",
            "H \t ☉ at time",
            null,
            null, null, null,
            null, null, null, null, null,
            null, null, null, null
    };
    private String[] overlapDisplay, overlapDisplay1;
    private String[] minorTitles;
    private String[] minorDesc;
    private String[] majorTitles;
    private String[] majorDesc;
    private String[] ratingLabels;
    private int[] ratingBrackets;
    private boolean is24 = false;
    private String[] location = null;

    private String template_title = null, template_desc = null, template_location = null;
    public static final String DEF_TEMPLATE_TITLE = "%M %s%h";
    public static final String DEF_TEMPLATE_DESCRIPTION = "%M (%phase)\n\n%stars%h\n%rating\n\n%note\n%H";
    public static final String DEF_TEMPLATE_LOCATION = "%loc";
    public static final boolean[] DEF_TEMPLATE_FLAGS = new boolean[] { true, true, true, true };
    private int DEF_CALENDAR_COLOR = Color.DKGRAY;

    private boolean initialized = false;
    private void initResources(Context context)
    {
        if (initialized) {
            return;
        }

        SuntimesInfo config = SuntimesInfo.queryInfo(context);
        is24 = config.getOptions(context).time_is24;
        location = config.location;

        moonPhaseDisplay = initMoonPhaseDisplay(context);

        majorTitle = context.getString(R.string.calendar_event_title_major);
        majorTitles = new String[] {majorTitle, majorTitle};
        minorTitle = context.getString(R.string.calendar_event_title_minor);
        minorTitles = new String[] {minorTitle, minorTitle};

        overlapDisplay = context.getResources().getStringArray(R.array.solunarevent_overlap);
        overlapDisplay1 = context.getResources().getStringArray(R.array.solunarevent_overlap1);
        ratingLabels = context.getResources().getStringArray(R.array.ratings_labels);
        ratingBrackets = context.getResources().getIntArray(R.array.ratings_brackets);
        eventLabels = new String[] {
                context.getString(R.string.label_moonrise),
                context.getString(R.string.label_moonset),
                context.getString(R.string.label_moonnoon),
                context.getString(R.string.label_moonnight)
        };
        titlePattern = context.getString(R.string.calendar_event_title_pattern0);
        descPattern = context.getString(R.string.calendar_event_desc_pattern1);
        minorDesc = new String[] {context.getString(R.string.calendar_event_desc_pattern0, eventLabels[0], descPattern), context.getString(R.string.calendar_event_desc_pattern0, eventLabels[1], descPattern)};
        majorDesc = new String[] {context.getString(R.string.calendar_event_desc_pattern0, eventLabels[2], descPattern), context.getString(R.string.calendar_event_desc_pattern0, eventLabels[3], descPattern)};

        //String[] template_values = CalendarHelper.queryCalendarTemplate(context, CALENDAR_NAME);
        String[] template_values = queryCalendarTemplate(context, CALENDAR_NAME);
        template_title = ((template_values[0] != null) ? template_values[0] : DEF_TEMPLATE_TITLE);
        template_desc = ((template_values[1] != null) ? template_values[1] : DEF_TEMPLATE_DESCRIPTION);
        template_location = ((template_values[2] != null) ? template_values[2] : DEF_TEMPLATE_LOCATION);
        templateStrings = new String[] { majorTitle, minorTitle,
                ratingLabels[0], ratingLabels[1], ratingLabels[2], ratingLabels[3],
                eventLabels[0], eventLabels[1], eventLabels[2], eventLabels[3],
                moonPhaseDisplay.get("NEW"), moonPhaseDisplay.get("WAXING_CRESCENT"), moonPhaseDisplay.get("FIRST_QUARTER"), moonPhaseDisplay.get("WAXING_GIBBOUS"),
                moonPhaseDisplay.get("FULL"), moonPhaseDisplay.get("WANING_GIBBOUS"), moonPhaseDisplay.get("THIRD_QUARTER"), moonPhaseDisplay.get("WANING_CRESCENT")
        };
        templateFlagLabels = new String[] { eventLabels[0], eventLabels[2], eventLabels[1], eventLabels[3] };
        templatePatternHelp = new String[]
        {
                context.getString(R.string.pattern_help_event), null,
                context.getString(R.string.pattern_help_type),
                context.getString(R.string.pattern_help_rating),
                context.getString(R.string.pattern_help_note),
                context.getString(R.string.pattern_help_stars),
                context.getString(R.string.pattern_help_s),
                context.getString(R.string.pattern_help_r),
                context.getString(R.string.pattern_help_h),
                context.getString(R.string.pattern_help_H),
                null,
                null, null, null,
                null, null, null, null, null,
                null, null, null, null
        };

        DEF_CALENDAR_COLOR = ContextCompat.getColor(context, R.color.calendar_color);

        initialized = true;
    }

    protected HashMap<String, String> getMoonPhaseDisplay(@Nullable String[] strings)
    {
        HashMap<String, String> map = new HashMap<>(moonPhaseDisplay);
        if (hasIndex(strings, 17))
        {
            map.put("NEW", strings[10]);
            map.put("WAXING_CRESCENT", strings[11]);
            map.put("FIRST_QUARTER", strings[12]);
            map.put("WAXING_GIBBOUS", strings[13]);
            map.put("FULL", strings[14]);
            map.put("WANING_GIBBOUS", strings[15]);
            map.put("THIRD_QUARTER", strings[16]);
            map.put("WANING_CRESCENT", strings[17]);
        }
        return map;
    }

    protected HashMap<String, String> initMoonPhaseDisplay(Context context)
    {
        HashMap<String, String> map = new HashMap<>();
        map.put("NEW", context.getString(com.forrestguice.suntimes.addon.R.string.timeMode_moon_new));
        map.put("WAXING_CRESCENT", context.getString(com.forrestguice.suntimes.addon.R.string.timeMode_moon_waxingcrescent));
        map.put("FIRST_QUARTER", context.getString(com.forrestguice.suntimes.addon.R.string.timeMode_moon_firstquarter));
        map.put("WAXING_GIBBOUS", context.getString(com.forrestguice.suntimes.addon.R.string.timeMode_moon_waxinggibbous));
        map.put("FULL", context.getString(com.forrestguice.suntimes.addon.R.string.timeMode_moon_full));
        map.put("WANING_GIBBOUS", context.getString(com.forrestguice.suntimes.addon.R.string.timeMode_moon_waninggibbous));
        map.put("THIRD_QUARTER", context.getString(com.forrestguice.suntimes.addon.R.string.timeMode_moon_thirdquarter));
        map.put("WANING_CRESCENT", context.getString(com.forrestguice.suntimes.addon.R.string.timeMode_moon_waningcrescent));
        return map;
    }

    public static String[] queryCalendarTemplate(@com.forrestguice.suntimes.annotation.NonNull Context context, @com.forrestguice.suntimes.annotation.NonNull String calendarName)
    {
        String[] elements = new String[3];
        ContentResolver resolver = context.getContentResolver();
        if (resolver != null)
        {
            Uri uri = Uri.parse("content://" + CalendarEventTemplateContract.AUTHORITY + "/" + CalendarEventTemplateContract.QUERY_TEMPLATE + "/" + calendarName);
            try {
                Cursor cursor = resolver.query(uri, CalendarEventTemplateContract.QUERY_TEMPLATE_PROJECTION, null, null, null);
                if (cursor != null)
                {
                    cursor.moveToFirst();
                    if (!cursor.isAfterLast())
                    {
                        int i_template_title = cursor.getColumnIndex(CalendarEventTemplateContract.COLUMN_TEMPLATE_TITLE);
                        int i_template_desc = cursor.getColumnIndex(CalendarEventTemplateContract.COLUMN_TEMPLATE_DESCRIPTION);
                        int i_template_location = cursor.getColumnIndex(CalendarEventTemplateContract.COLUMN_TEMPLATE_LOCATION);
                        elements[0] = (i_template_title >= 0 ? cursor.getString(i_template_title) : null);
                        elements[1] = (i_template_desc >= 0 ? cursor.getString(i_template_desc) : null);
                        elements[2] = (i_template_location >= 0 ? cursor.getString(i_template_location) : null);
                    }
                    cursor.close();
                }

            } catch (SecurityException e) {
                Log.e("CalendarHelper", "queryCalendarTemplate: Unable to access " + CalendarEventTemplateContract.AUTHORITY + "! " + e);
            }
        }
        return elements;
    }

    public Cursor queryCalendarContent(long[] range, @NonNull Uri uri, @Nullable String[] projection, @Nullable String selection, @Nullable String[] selectionArgs, @Nullable String sortOrder)
    {
        String[] columns = (projection != null ? projection : QUERY_CALENDAR_CONTENT_PROJECTION);
        MatrixCursor cursor = new MatrixCursor(columns);

        Context context = getContext();
        if (context != null)
        {
            ContentResolver resolver = context.getContentResolver();
            if (resolver != null)
            {
                String[] template = CalendarHelper.queryCalendarTemplate(context, CALENDAR_NAME);    // [0:title, 1:desc, 2:location]
                String[] strings = CalendarHelper.queryCalendarTemplateStrings(context, CALENDAR_NAME);
                boolean[] flags = CalendarHelper.queryCalendarTemplateFlags(context, CALENDAR_NAME);

                CalendarHelper.addEventValuesToCursor(cursor,
                        readCursor(queryCursor(resolver, new long[] {range[0], range[1]}),
                                template, flags, strings));
            } else {
                Log.e(getClass().getSimpleName(),"Unable to getContentResolver!");
            }
        } else Log.d("DEBUG", "context is null!");
        return cursor;
    }

    private Cursor queryCursor(ContentResolver resolver, long[] window)
    {
        Uri uri = Uri.parse("content://" + SolunarProviderContract.AUTHORITY + "/" + SolunarProviderContract.QUERY_SOLUNAR + "/" + window[0] + "-" + window[1]);
        Cursor cursor = resolver.query(uri, SolunarProviderContract.QUERY_SOLUNAR_PROJECTION, null, null, null);
        if (cursor == null) {
            Log.e(getClass().getSimpleName(), "Failed to resolve URI! " + uri);
        }
        return cursor;
    }

    private ArrayList<ContentValues> readCursor(Cursor cursor, @Nullable String[] template0, @Nullable boolean[] templateFlags, @Nullable String[] templateStrings)
    {
        Context context = getContext();
        if (cursor == null || context == null) {
            return null;
        }
        cursor.moveToFirst();

        String[] template = new String[] { DEF_TEMPLATE_TITLE, DEF_TEMPLATE_DESCRIPTION, DEF_TEMPLATE_LOCATION };
        if (template0 != null && template0.length >= 3)
        {
            for (int i=0; i<template.length; i++) {
                if (template0[i] != null) {
                    template[i] = template0[i];
                }
            }
        }
        if (templateFlags == null) {
            templateFlags = DEF_TEMPLATE_FLAGS;
        }

        ContentValues values = TemplatePatterns.createContentValues(null, context.getString(R.string.calendar_solunar_displayName));
        values = TemplatePatterns.createContentValues(values, location);
        values.put(TemplatePatterns.pattern_summary.getPattern(), context.getString(R.string.calendar_solunar_summary));
        values.put(TemplatePatterns.pattern_color.getPattern(), DEF_CALENDAR_COLOR);    // TODO: color from SuntimesCalendars

        int[] i_riseset = new int[] { cursor.getColumnIndex(SolunarProviderContract.COLUMN_SOLUNAR_SUNRISE), cursor.getColumnIndex(COLUMN_SOLUNAR_SUNSET) };
        int[] i_minor = new int[] { cursor.getColumnIndex(SolunarProviderContract.COLUMN_SOLUNAR_PERIOD_MOONRISE), cursor.getColumnIndex(SolunarProviderContract.COLUMN_SOLUNAR_PERIOD_MOONSET) };
        int[] i_minor_overlap = new int[] { cursor.getColumnIndex(SolunarProviderContract.COLUMN_SOLUNAR_PERIOD_MOONRISE_OVERLAP), cursor.getColumnIndex(SolunarProviderContract.COLUMN_SOLUNAR_PERIOD_MOONSET_OVERLAP) };

        int[] i_major = new int[] { cursor.getColumnIndex(SolunarProviderContract.COLUMN_SOLUNAR_PERIOD_MOONNOON), cursor.getColumnIndex(SolunarProviderContract.COLUMN_SOLUNAR_PERIOD_MOONNIGHT) };
        int[] i_major_overlap = new int[] { cursor.getColumnIndex(SolunarProviderContract.COLUMN_SOLUNAR_PERIOD_MOONNOON_OVERLAP), cursor.getColumnIndex(SolunarProviderContract.COLUMN_SOLUNAR_PERIOD_MOONNIGHT_OVERLAP) };

        int i_minor_length = cursor.getColumnIndexOrThrow(SolunarProviderContract.COLUMN_SOLUNAR_PERIOD_MINOR_LENGTH);
        int i_major_length = cursor.getColumnIndexOrThrow(SolunarProviderContract.COLUMN_SOLUNAR_PERIOD_MAJOR_LENGTH);
        int i_dayRating = cursor.getColumnIndexOrThrow(SolunarProviderContract.COLUMN_SOLUNAR_RATING);
        int i_reasons = cursor.getColumnIndexOrThrow(COLUMN_SOLUNAR_RATING_REASONS);
        int i_moonPhase = cursor.getColumnIndexOrThrow(SolunarProviderContract.COLUMN_SOLUNAR_MOON_PHASE);
        int i_moonIllum = cursor.getColumnIndexOrThrow(SolunarProviderContract.COLUMN_SOLUNAR_MOON_ILLUMINATION);

        long minor_period_length = cursor.getLong(i_minor_length);
        long major_period_length = cursor.getLong(i_major_length);

        String[] ratingLabels1 = (hasIndex(templateStrings, 5)
                ? new String[] { templateStrings[2], templateStrings[3], templateStrings[4], templateStrings[5] }
                : ratingLabels);

        String[] eventLabels1 = (hasIndex(templateStrings, 9)
                ? new String[] {templateStrings[6], templateStrings[7], templateStrings[8], templateStrings[9] }
                : eventLabels);

        HashMap<String,String> moonPhaseString = getMoonPhaseDisplay(templateStrings);

        ArrayList<String> titles = new ArrayList<>();
        ArrayList<String> desc = new ArrayList<>();
        ArrayList<Integer> index = new ArrayList<>();

        ArrayList<ContentValues> eventValues = new ArrayList<>();
        while (!cursor.isAfterLast())
        {
            double dayRating = cursor.getDouble(i_dayRating);
            String dayRatingDisplay = DisplayStrings.formatRating(dayRating, ratingBrackets, ratingLabels1);
            values.put(SolunarTemplatePatterns.pattern_rating.getPattern(), dayRatingDisplay);
            values.put(SolunarTemplatePatterns.pattern_stars.getPattern(), DisplayStrings.formatStars(context, dayRating, true));
            values.put(SolunarTemplatePatterns.pattern_s.getPattern(), DisplayStrings.formatStars(context, dayRating, false));
            values.put(SolunarTemplatePatterns.pattern_r.getPattern(), "" + (int)(dayRating * 4));
            values.put(SolunarTemplatePatterns.pattern_n.getPattern(), "4");

            String[] explanation = cursor.getString(i_reasons).split("\\|");
            String explanationDisplay = DisplayStrings.formatRatingExplanation(context, explanation);
            values.put(SolunarTemplatePatterns.pattern_note.getPattern(), explanationDisplay);

            String phase = cursor.getString(i_moonPhase);
            String phaseDisplay = moonPhaseString.get(phase);
            values.put(TemplatePatterns.pattern_phase.getPattern(), phaseDisplay);

            double illumination = cursor.getDouble(i_moonIllum);
            String illuminationDisplay = DisplayStrings.formatIllumination(context, illumination);
            values.put(TemplatePatterns.pattern_illum.getPattern(), illuminationDisplay);

            CharSequence[] riseset = new CharSequence[] { "",
                    DisplayStrings.formatTime(context, cursor.getLong(i_riseset[0]), TimeZone.getDefault(), is24),
                    DisplayStrings.formatTime(context, cursor.getLong(i_riseset[1]), TimeZone.getDefault(), is24) };

            if (templateFlags[0] || templateFlags[2])    // minor periods
            {
                titles.clear();
                desc.clear();
                index.clear();

                int j = (templateFlags[0] ? 0 : 1);
                int n = (templateFlags[2] ? 2 : 1);

                for (int i=j; i<n; i++)
                {
                    int minor_overlap = cursor.getInt(i_minor_overlap[i]);
                    String title = (hasIndex(templateStrings, 1) ? templateStrings[1] : minorTitles[i]);
                    String titleDisplay = String.format(titlePattern, title, overlapDisplay1[minor_overlap]);
                    values.put(SolunarTemplatePatterns.pattern_type.getPattern(), titleDisplay);
                    values.put(TemplatePatterns.pattern_event.getPattern(), eventLabels1[i]);
                    values.put(TemplatePatterns.pattern_em.getPattern(), cursor.getLong(i_minor[i]));
                    values.put(SolunarTemplatePatterns.pattern_h.getPattern(), overlapDisplay1[minor_overlap]);
                    values.put(SolunarTemplatePatterns.pattern_H.getPattern(), String.format(overlapDisplay[minor_overlap], riseset[minor_overlap]));

                    titles.add(SolunarTemplatePatterns.replaceSubstitutions(template[0], values));
                    desc.add(SolunarTemplatePatterns.replaceSubstitutions(template[1], values));
                    index.add(i_minor[i]);
                }
                String locationDisplay = SolunarTemplatePatterns.replaceSubstitutions(template[2], values);

                addPeriods(eventValues, cursor, toArray(index), titles.toArray(new String[0]), desc.toArray(new String[0]), locationDisplay, minor_period_length);
            }

            if (templateFlags[1] || templateFlags[3])    // major periods
            {
                titles.clear();
                desc.clear();
                index.clear();

                int j = (templateFlags[1] ? 0 : 1);
                int n = (templateFlags[3] ? 2 : 1);

                for (int i=j; i<n; i++)
                {
                    int major_overlap = cursor.getInt(i_major_overlap[i]);
                    String title = (hasIndex(templateStrings, 0) ? templateStrings[0] : majorTitles[i]);
                    String titleDisplay = String.format(titlePattern, title, overlapDisplay1[major_overlap]);
                    values.put(SolunarTemplatePatterns.pattern_type.getPattern(), titleDisplay);
                    values.put(TemplatePatterns.pattern_event.getPattern(), eventLabels1[i+2]);   // offset by 2 (minor events)
                    values.put(TemplatePatterns.pattern_em.getPattern(), cursor.getLong(i_major[i]));
                    values.put(SolunarTemplatePatterns.pattern_h.getPattern(), overlapDisplay1[major_overlap]);
                    values.put(SolunarTemplatePatterns.pattern_H.getPattern(), String.format(overlapDisplay[major_overlap], riseset[major_overlap]));

                    titles.add(SolunarTemplatePatterns.replaceSubstitutions(template[0], values));
                    desc.add(SolunarTemplatePatterns.replaceSubstitutions(template[1], values));  // String.format(majorDesc[i], phaseDisplay, dayRatingDisplay, String.format(overlapDisplay[major_overlap], riseset[major_overlap]));
                    index.add(i_major[i]);
                }
                String locationDisplay = SolunarTemplatePatterns.replaceSubstitutions(template[2], values);
                addPeriods(eventValues, cursor, toArray(index), titles.toArray(new String[0]), desc.toArray(new String[0]), locationDisplay, major_period_length);
            }
            cursor.moveToNext();
        }
        cursor.close();
        return eventValues;
    }

    private static int[] toArray(ArrayList<Integer> list)
    {
        int[] r = new int[list.size()];
        for (int i=0; i<list.size(); i++) {
            r[i] = list.get(i);
        }
        return r;
    }

    private static boolean hasIndex(@Nullable String[] values, int i) {
        return ((values != null && i < values.length));
    }

    private void addPeriods(@NonNull ArrayList<ContentValues> eventValues, @NonNull Cursor cursor, int[] index, String[] titles, String[] desc, String location, long periodLength )
    {
        for (int j=0; j<index.length; j++)
        {
            int i = index[j];
            if (i != -1 && !cursor.isNull(i))
            {
                Calendar eventStart = Calendar.getInstance();
                Calendar eventEnd = Calendar.getInstance();
                eventStart.setTimeInMillis(cursor.getLong(i));
                eventEnd.setTimeInMillis(eventStart.getTimeInMillis() + periodLength);
                eventValues.add(CalendarHelper.createEventValues(titles[j], desc[j], location, eventStart, eventEnd));
            }
        }
    }

    /**
     * querySolunarConfig
     */
    public Cursor querySolunarConfig(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection, @Nullable String[] selectionArgs, @Nullable String sortOrder)
    {
        String[] columns = (projection != null ? projection : QUERY_SOLUNAR_CONFIG_PROJECTION);
        MatrixCursor cursor = new MatrixCursor(columns);

        Context context = getContext();
        if (context != null)
        {
            SuntimesInfo config = SuntimesInfo.queryInfo(context);
            Object[] row = new Object[columns.length];
            for (int i=0; i<columns.length; i++)
            {
                switch (columns[i])
                {
                    case COLUMN_SOLUNAR_CONFIG_PROVIDER_VERSION:
                        row[i] = SolunarProviderContract.VERSION_NAME;
                        break;

                    case COLUMN_SOLUNAR_CONFIG_PROVIDER_VERSION_CODE:
                        row[i] = SolunarProviderContract.VERSION_CODE;
                        break;

                    case COLUMN_SOLUNAR_CONFIG_APP_VERSION:
                        row[i] = BuildConfig.VERSION_NAME + (BuildConfig.DEBUG ? " [" + BuildConfig.BUILD_TYPE + "]" : "");
                        break;

                    case COLUMN_SOLUNAR_CONFIG_APP_VERSION_CODE:
                        row[i] = BuildConfig.VERSION_CODE;
                        break;

                    default:
                        row[i] = null;
                        break;
                }
            }
            cursor.addRow(row);

        } else Log.d("DEBUG", "context is null!");
        return cursor;
    }

    /**
     * parseDateRange
     */
    public static long[] parseDateRange(@Nullable String rangeSegment)
    {
        long[] retValue = new long[2];
        String[] rangeString = ((rangeSegment != null) ? rangeSegment.split("-") : new String[0]);
        if (rangeString.length == 2)
        {
            try {
                retValue[0] = Long.parseLong(rangeString[0]);
                retValue[1] = Long.parseLong(rangeString[1]);

            } catch (NumberFormatException e) {
                Log.w("parseDateRange", "Invalid range! " + rangeSegment);
                retValue[0] = retValue[1] = Calendar.getInstance().getTimeInMillis();
            }
        } else {
            Log.w("parseDateRange", "Invalid range! " + rangeSegment);
            retValue[0] = retValue[1] = Calendar.getInstance().getTimeInMillis();
        }
        return retValue;
    }

    protected String toString(String[] array, String delimiter)
    {
        StringBuilder result = new StringBuilder();
        for (int i=0; i<array.length; i++) {
            result.append(array[i]);
            result.append((i != array.length-1) ? delimiter : "");
        }
        return result.toString();
    }

}
