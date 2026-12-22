/*
 * Copyright (C) 2026 mipusinit
 * Copyright (C) 2026 Shorttuxgit
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * Modified by Shorttuxgit, 2026.
 */

package io.github.shorttuxgit.focusfinder

import android.animation.Animator
import android.animation.AnimatorInflater
import android.annotation.SuppressLint
import android.app.Application
import android.appwidget.AppWidgetManager
import android.content.ClipData
import android.content.ComponentName
import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.MutableContextWrapper
import android.content.SharedPreferences
import android.content.UriMatcher
import android.content.pm.PackageManager
import android.content.res.AssetFileDescriptor
import android.content.res.Configuration
import android.database.Cursor
import android.database.MatrixCursor
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Paint.Style
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.PorterDuff
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.media.MediaMetadata
import android.net.Uri
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.cardemulation.CardEmulation
import android.nfc.cardemulation.HostApduService
import android.nfc.tech.Ndef
import android.os.Bundle
import android.os.Parcel
import android.os.ParcelFileDescriptor
import android.os.Parcelable
import android.provider.OpenableColumns
import android.text.Editable
import android.text.Layout
import android.text.Layout.Alignment
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.LeadingMarginSpan
import android.text.style.LineBackgroundSpan
import android.text.style.LineHeightSpan
import android.text.style.MetricAffectingSpan
import android.text.style.RelativeSizeSpan
import android.text.style.ReplacementSpan
import android.text.style.StyleSpan
import android.util.Log
import android.util.TypedValue
import android.util.Xml
import android.view.GestureDetector
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.AdapterView
import android.widget.AdapterView.OnItemSelectedListener
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.CursorAdapter
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SearchView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.ColorInt
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatSpinner
import androidx.appcompat.widget.ContentFrameLayout
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.edit
import androidx.core.graphics.drawable.toBitmap
import androidx.core.graphics.scale
import androidx.core.graphics.withClip
import androidx.core.graphics.withScale
import androidx.core.graphics.withTranslation
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.children
import androidx.core.view.updatePadding
import androidx.core.widget.TextViewCompat
import androidx.credentials.CreatePasswordRequest
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetPasswordOption
import androidx.credentials.exceptions.CreateCredentialException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.Transaction
import androidx.room.concurrent.AtomicBoolean
import androidx.room.concurrent.AtomicInt
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.vectordrawable.graphics.drawable.VectorDrawableCompat
import com.google.android.material.color.DynamicColors
import com.google.android.material.tabs.TabLayout
import androidx.core.os.ParcelCompat
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import com.google.gson.Gson
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlSerializer
import java.io.ByteArrayOutputStream
import java.io.ObjectOutputStream
import java.io.Serializable
import java.io.StringWriter
import java.lang.Integer.min
import java.math.BigInteger
import java.nio.ByteBuffer
import java.text.SimpleDateFormat
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Collections
import java.util.Date
import java.util.GregorianCalendar
import java.util.Hashtable
import java.util.Locale
import java.util.Timer
import java.util.TimerTask
import java.util.concurrent.Executors
import java.util.concurrent.Semaphore
import java.util.stream.Collectors
import java.util.zip.Deflater
import java.util.zip.Inflater
import kotlin.concurrent.thread
import kotlin.math.abs
import kotlin.math.absoluteValue
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlin.time.DurationUnit
import kotlin.time.toDuration

fun xml_tag_read_text(parser: XmlPullParser) : String
{
    var res = "";
    while(parser.next() == XmlPullParser.TEXT)
        res += parser.text;
    return res;
}
fun xml_read_tag(parser : XmlPullParser, tagn : String) : String
{
    parser.require(XmlPullParser.START_TAG, null, tagn);
    val s = xml_tag_read_text(parser);
    parser.require(XmlPullParser.END_TAG, null, tagn);
    return s;
}
fun xml_skip(parser : XmlPullParser)
{
    var di = 1;
    while(di > 0)
    {
        val ev = parser.next();
        if(ev == XmlPullParser.START_TAG)
            di++;
        else if(ev == XmlPullParser.END_TAG)
            di--;
    }
}
enum class flashcard_maths_id
{
    MATHS_ADD,
    MATHS_SUB,
    MATHS_PLUS_MINUS,
    MATHS_MINUS_PLUS,
    MATHS_DOT,
    MATHS_CROSS,
    MATHS_DIV,
    MATHS_POW,
    MATHS_FRACT,
    MATHS_SQRT,
    MATHS_IDENT,
    MATHS_SUBSCRIPT,
    MATHS_BAR,
    MATHS_RHO,
    MATHS_COLON,
    MATHS_PERCENTAGE,
    MATHS_EQUAL,
    MATHS_GT,
    MATHS_LT,
    MATHS_GTE,
    MATHS_LTE,
    MATHS_LSIGMA,
    MATHS_LBRACKET,
    MATHS_RBRACKET,
    MATHS_LCURL,
    MATHS_RCURL,
    MATHS_BELONGS,
    MATHS_REAL,
    MATHS_COMMA,
    MATHS_UNION,
    MATHS_INTERSECT,
    MATHS_MATRIX,
    MATHS_DET,
}
data class maths_matrix_row(
    var cols_done : Int,
    var row : MutableList<List<flashcard_maths_op>>
);
class maths_matrix(val num_cols : Int, val rows : ArrayList<maths_matrix_row> = ArrayList())
{
    fun new_row() : Int
    {
        val list = MutableList<List<flashcard_maths_op>>(num_cols, {emptyList()});
        rows.add(maths_matrix_row(0, list));
        return rows.size-1;
    }
    fun add_column_to_row(row : Int, dat : List<flashcard_maths_op>)
    {
        val lp = rows.get(row);
        lp.row[lp.cols_done++] = dat;
    }
    fun get_by_row_col(row : Int, col : Int) : List<flashcard_maths_op>
    {
        return rows[row].row[col];
    }
};
class flashcard_maths_op(
    val id : flashcard_maths_id,
)
{
    var opers_1 : List<flashcard_maths_op> = emptyList();
    var opers_2 : List<flashcard_maths_op> = emptyList();
    var data : String = "";
    var matrix_data : maths_matrix? = null;

    constructor(ident : flashcard_maths_id, opers : List<flashcard_maths_op>) : this(ident)
    {
        opers_1 = opers;
    }
    constructor(ident : flashcard_maths_id, opers1 : List<flashcard_maths_op>, opers2 : List<flashcard_maths_op>) : this(ident)
    {
        opers_1 = opers1;
        opers_2 = opers2
    }
    constructor(ident : flashcard_maths_id, d : String) : this(ident)
    {
        data = d;
    }
    constructor(ident : flashcard_maths_id, mc : maths_matrix) : this(ident)
    {
        matrix_data = mc;
    }

    override fun toString(): String {
        if(matrix_data != null)
            return "$id[${matrix_data?.rows?.size}x${matrix_data?.num_cols}]";
        if(opers_1.isEmpty() && opers_2.isEmpty() && data.isEmpty())
            return id.toString();
        if(data.isNotEmpty())
            return "$id[$data]";
        if(opers_2.isNotEmpty())
            return "$id {${opers_1.joinToString(" ")}} {${opers_2.joinToString(" ")}}";
        return "$id {${opers_1.joinToString(" ")}}";
    }
    fun maths_ident() : String
    {
        val s = StringBuilder();
        for(ch in data)
        {
            if(norm_to_maths.contains(ch.toString()))
                s.append(norm_to_maths[ch.toString()])
            else if(ch == '\'')
                s.append(",");
            else
                s.append(ch);
        }
        return s.toString();
    }
    companion object
    {
        val norm_to_maths = mapOf(
            "a" to "\uD835\uDC4E",
            "b" to "\uD835\uDC4F",
            "c" to "\uD835\uDC50",
            "d" to "\uD835\uDC51",
            "e" to "\uD835\uDC52",
            "f" to "\uD835\uDC53",
            "g" to "\uD835\uDC54",
            "h" to "ℎ",
            "i" to "\uD835\uDC56",
            "j" to "\uD835\uDC57",
            "k" to "\uD835\uDC58",
            "l" to "\uD835\uDC59",
            "m" to "\uD835\uDC5A",
            "n" to "\uD835\uDC5B",
            "o" to "\uD835\uDC5C",
            "p" to "\uD835\uDC5D",
            "q" to "\uD835\uDC5E",
            "r" to "\uD835\uDC5F",
            "s" to "\uD835\uDC60",
            "t" to "\uD835\uDC61",
            "u" to "\uD835\uDC62",
            "v" to "\uD835\uDC63",
            "w" to "\uD835\uDC64",
            "x" to "\uD835\uDC65",
            "y" to "\uD835\uDC66",
            "z" to "\uD835\uDC67",

            "A" to "\uD835\uDC34",
            "B" to "\uD835\uDC35",
            "C" to "\uD835\uDC36",
            "D" to "\uD835\uDC37",
            "E" to "\uD835\uDC38",
            "F" to "\uD835\uDC39",
            "G" to "\uD835\uDC3A",
            "H" to "\uD835\uDC3B",
            "I" to "\uD835\uDC3C",
            "J" to "\uD835\uDC3D",
            "K" to "\uD835\uDC3E",
            "L" to "\uD835\uDC3F",
            "M" to "\uD835\uDC40",
            "N" to "\uD835\uDC41",
            "O" to "\uD835\uDC42",
            "P" to "\uD835\uDC43",
            "Q" to "\uD835\uDC44",
            "R" to "\uD835\uDC45",
            "S" to "\uD835\uDC46",
            "T" to "\uD835\uDC47",
            "U" to "\uD835\uDC48",
            "V" to "\uD835\uDC49",
            "W" to "\uD835\uDC4A",
            "X" to "\uD835\uDC4B",
            "Y" to "\uD835\uDC4C",
            "Z" to "\uD835\uDC4D",
        )
        fun deserialise(data : String) : List<flashcard_maths_op>
        {
            return Gson().fromJson(data, (Array<flashcard_maths_op>)::class.java).toList();
        }
        fun serialise(ops : List<flashcard_maths_op>) : String
        {
            return Gson().toJson(ops.toTypedArray());
        }
    }
}
class flashcard_deck_maths
{
    companion object {
        var keywords = mapOf(
            "over" to Pair(flashcard_maths_id.MATHS_FRACT, 2),
            "sqrt" to Pair(flashcard_maths_id.MATHS_SQRT, 1),
            "cross" to Pair(flashcard_maths_id.MATHS_CROSS, 0),
            "pow" to Pair(flashcard_maths_id.MATHS_POW, 2),
            "subs" to Pair(flashcard_maths_id.MATHS_SUBSCRIPT, 1),
            "bar" to Pair(flashcard_maths_id.MATHS_BAR, 1),
            "rho" to Pair(flashcard_maths_id.MATHS_RHO, 0),
            "lt" to Pair(flashcard_maths_id.MATHS_LT, 0),
            "gt" to Pair(flashcard_maths_id.MATHS_GT, 0),
            "lte" to Pair(flashcard_maths_id.MATHS_LTE, 0),
            "gte" to Pair(flashcard_maths_id.MATHS_GTE, 0),
            "lsigma" to Pair(flashcard_maths_id.MATHS_LSIGMA, 0),
            "belongs" to Pair(flashcard_maths_id.MATHS_BELONGS, 0),
            "real" to Pair(flashcard_maths_id.MATHS_REAL, 0),
            "union" to Pair(flashcard_maths_id.MATHS_UNION, 0),
            "intersect" to Pair(flashcard_maths_id.MATHS_INTERSECT, 0),
        )
        var mbym_keys = mapOf(
            "matrix" to flashcard_maths_id.MATHS_MATRIX,
            "det" to flashcard_maths_id.MATHS_DET,
        )
        var math_chs = mapOf(
            '/' to flashcard_maths_id.MATHS_DIV,
            '*' to flashcard_maths_id.MATHS_DOT,
            '=' to flashcard_maths_id.MATHS_EQUAL,
            ':' to flashcard_maths_id.MATHS_COLON,
            '(' to flashcard_maths_id.MATHS_LBRACKET,
            ')' to flashcard_maths_id.MATHS_RBRACKET,
            ',' to flashcard_maths_id.MATHS_COMMA,
        )

        var maths_info = mapOf(
            flashcard_maths_id.MATHS_ADD to Triple(0,"+","+"),
            flashcard_maths_id.MATHS_SUB to Triple(0,"-","−"),
            flashcard_maths_id.MATHS_PLUS_MINUS to Triple(0,"+-","±"),
            flashcard_maths_id.MATHS_MINUS_PLUS to Triple(0,"-+","∓"),
            flashcard_maths_id.MATHS_DOT to Triple(0,"*","⋅"),
            flashcard_maths_id.MATHS_EQUAL to Triple(0,"=","="),
            flashcard_maths_id.MATHS_LBRACKET to Triple(0,"(","("),
            flashcard_maths_id.MATHS_RBRACKET to Triple(0,")",")"),
            flashcard_maths_id.MATHS_LCURL to Triple(0,"{","{"),
            flashcard_maths_id.MATHS_RCURL to Triple(0,"}","}"),
            flashcard_maths_id.MATHS_LT to Triple(0,"lt","<"),
            flashcard_maths_id.MATHS_GT to Triple(0,"gt",">"),
            flashcard_maths_id.MATHS_LTE to Triple(0,"lte","≤"),
            flashcard_maths_id.MATHS_GTE to Triple(0,"gte","≥"),
            flashcard_maths_id.MATHS_CROSS to Triple(0,"cross","⨯"),
            flashcard_maths_id.MATHS_DIV to Triple(0,"/","÷"),
            flashcard_maths_id.MATHS_COLON to Triple(0, ":", ":"),
            flashcard_maths_id.MATHS_COMMA to Triple(0, ",", ","),
            flashcard_maths_id.MATHS_POW to Triple(2,"pow",""),
            flashcard_maths_id.MATHS_FRACT to Triple(2,"over",""),
            flashcard_maths_id.MATHS_SQRT to Triple(1,"sqrt",""),
            flashcard_maths_id.MATHS_IDENT to Triple(3,"",""),
            flashcard_maths_id.MATHS_SUBSCRIPT to Triple(1,"subs",""),
            flashcard_maths_id.MATHS_BAR to Triple(1,"bar",""),
            flashcard_maths_id.MATHS_RHO to Triple(0, "rho", "ρ"),
            flashcard_maths_id.MATHS_LSIGMA to Triple(0, "lsigma", "σ"),
            flashcard_maths_id.MATHS_BELONGS to Triple(0, "belongs", "∈"),
            flashcard_maths_id.MATHS_REAL to Triple(0, "real", "ℝ"),
            flashcard_maths_id.MATHS_INTERSECT to Triple(0, "intersect", "∩"),
            flashcard_maths_id.MATHS_UNION to Triple(0, "union", "∪"),
            flashcard_maths_id.MATHS_PERCENTAGE to Triple(0, "%%", "%"),
            flashcard_maths_id.MATHS_MATRIX to Triple(4, "matrix", ""),
            flashcard_maths_id.MATHS_DET to Triple(4, "det", ""),
        )
        fun parse_term(text: String, ix : Int) : Pair<Int, List<flashcard_maths_op>> {
            val ops = ArrayList<flashcard_maths_op>();
            var i = ix;
            var prev = '.';
            val do_end = { ch : Char ->
                if(prev == '+')
                    ops.add(flashcard_maths_op(flashcard_maths_id.MATHS_ADD));
                else if(prev == '-')
                    ops.add(flashcard_maths_op(flashcard_maths_id.MATHS_SUB));
                prev = ch;
            };
            var di = 1;
            while (i < text.length)
            {
                val ch = text[i];
                if (ch.isWhitespace()) {
                    i++;
                    do_end(ch);
                    continue;
                }
                if(ch == '}') {
                    if(--di <= 0)
                        break;
                    do_end(ch);
                    ops.add(flashcard_maths_op(flashcard_maths_id.MATHS_RCURL));
                }
                else if(ch == '{')
                {
                    do_end(ch);
                    di++;
                    ops.add(flashcard_maths_op(flashcard_maths_id.MATHS_LCURL));
                }
                else if (ch.isLetterOrDigit() || ch == '_') {
                    do_end(ch);
                    val op = parse_identn(text, i, false);
                    i = op.first;
                    ops.add(op.second ?: return Pair(i, emptyList()));
                    continue;
                }
                else if(ch == '%')
                {
                    do_end(ch);
                    val op = parse_identn(text, ++i, true);
                    i = op.first;
                    ops.add(op.second ?: return Pair(i, emptyList()));
                    continue;
                }
                else if(math_chs.containsKey(ch)) {
                    do_end(ch);
                    ops.add(flashcard_maths_op(math_chs[ch]!!))
                }
                else if(ch == '+')
                {
                    if(prev == '-') {
                        prev = '.';
                        ops.add(flashcard_maths_op(flashcard_maths_id.MATHS_PLUS_MINUS));
                    }
                    else if(prev == '+')
                        ops.add(flashcard_maths_op(flashcard_maths_id.MATHS_ADD));
                    else
                        prev = '+';
                }
                else if(ch == '-')
                {
                    if(prev == '+') {
                        prev = '.';
                        ops.add(flashcard_maths_op(flashcard_maths_id.MATHS_MINUS_PLUS));
                    }
                    else if(prev == '-')
                        ops.add(flashcard_maths_op(flashcard_maths_id.MATHS_SUB));
                    else
                        prev = '-';
                }
                i++
            }
            i++;
            return Pair(i, ops);
        }
        fun parse_identn(text: String, ix: Int, keyc : Boolean): Pair<Int, flashcard_maths_op?> {
            var data = "";
            var i = ix;
            var is_num = true;
            while (i < text.length) {
                val ch = text[i];
                if(ch.isLetter())
                    is_num = false;
                if (!ch.isDigit() && !ch.isLetter() && ch != '_' && (!(ch == '.' || ch == '\'') || !is_num))
                    break;
                data += ch;
                i++;
            }
            if(keyc && data == "%")
                return Pair(++i, flashcard_maths_op(flashcard_maths_id.MATHS_PERCENTAGE));

            val match_idx = mbym_keys.firstNotNullOfOrNull {
                val r = Regex("${it.key}[0-9]+x[0-9]+").find(data) ?: return@firstNotNullOfOrNull null;
                it.value;
            }
            if(keyc && match_idx != null)
            {
                val v1 = Regex("[0-9]+");
                val matches = v1.findAll(data).toList();
                val rows = matches[0].value.toInt();
                val cols = matches[1].value.toInt();

                val mc : maths_matrix = maths_matrix(cols);

                for(_i in 0 until rows)
                {
                    val row = mc.new_row();
                    for(col in 0 until cols)
                    {
                        while(i < text.length && text[i++] != '{');
                        val oi = parse_term(text, i);
                        i = oi.first;
                        mc.add_column_to_row(row, oi.second);
                    }
                }

                Log.println(Log.DEBUG, "matrix", "matrix $rows x $cols");
                return Pair(i, flashcard_maths_op(match_idx, mc));
            }
            if (keywords.containsKey(data) && keyc)
            {
                val tr = keywords[data]!!;
                if(tr.second == 0)
                    return Pair(i, flashcard_maths_op(tr.first));

                val dat = mutableListOf(emptyList<flashcard_maths_op>(), emptyList<flashcard_maths_op>());
                for(k in 0 until tr.second)
                {
                    while(i < text.length && text[i++] != '{');
                    val oi = parse_term(text, i);
                    i = oi.first;
                    dat[k] = oi.second;
                }
                when(tr.second)
                {
                    1 -> return Pair(i, flashcard_maths_op(tr.first, dat[0]));
                    2 -> return Pair(i, flashcard_maths_op(tr.first, dat[0], dat[1]));
                }
            }
            return Pair(i, flashcard_maths_op(flashcard_maths_id.MATHS_IDENT, data));
        }

        fun parse_maths_text(text: String): List<flashcard_maths_op> {
            val res = parse_term(text, 0);
            return res.second;
        }
        fun serialise_ops(ops : List<flashcard_maths_op>) : String {
            val str = StringBuilder();
            for(op in ops)
            {
                val text = maths_info[op.id]!!;
                val id = text.first;
                val addend = if(text.second.isNotEmpty() && text.second[0].isLetter()) "%" else "";
                when(id)
                {
                    0 -> {
                        str.append(" $addend${text.second} ");
                    }
                    1 -> {
                        str.append(" $addend${text.second} { ${serialise_ops(op.opers_1)} } ");
                    }
                    2 -> {
                        str.append(" $addend${text.second} { ${serialise_ops(op.opers_1)} } { ${serialise_ops(op.opers_2)} } ");
                    }
                    3 -> {
                        str.append(" ${op.data} ");
                    }
                    4 -> {
                        str.append(" $addend${text.second}${op.matrix_data!!.rows.size}x${op.matrix_data!!.num_cols} ");
                        for(row in op.matrix_data!!.rows)
                            for(col in row.row)
                                str.append(" { ${serialise_ops(col)} } ");
                    }
                }
            }
            return str.toString();
        }
    }
}
class flashcard_deck_xml
{
    companion object {
        fun trim_newlines(s : String, b : Boolean) = s.split("\r").joinToString("") {
            val t = it.trimStart();
            val b =if(t != it && !b) $" $t";
            else t;
            val c = b.trimEnd();
            if(c != b) $"$c ";
            else c;
        }.split("\n").joinToString("") {
            val t = it.trimStart();
            val b =if(t != it && !b) $" $t";
            else t;
            val c = b.trimEnd();
            if(c != b) $"$c ";
            else c;
        } to false;
        fun parse_brtext(parser : XmlPullParser, id : String, nl2 : Boolean) : Pair<String, Boolean>
        {
            var nl = nl2;
            parser.require(XmlPullParser.START_TAG, null, id);

            var text = StringBuilder();
            while(parser.next() != XmlPullParser.END_TAG) {
                if(parser.eventType == XmlPullParser.TEXT)
                    text.append(trim_newlines(parser.text, nl).let { nl = it.second; it.first });
                else if(parser.eventType == XmlPullParser.START_TAG)
                {
                    when(parser.name)
                    {
                        "br" -> {
                            xml_skip(parser);
                            val trimmed = text.trimEnd {
                                it.isWhitespace() && it != '\n'
                            }.toString() + "\n";
                            text.clear();
                            text.append(trimmed);
                            nl = true;
                        }
                        else -> xml_skip(parser);
                    }
                }
            }
            parser.require(XmlPullParser.END_TAG, null, id);
            return Pair(text.toString(), nl);
        }
        fun parse_list(parser : XmlPullParser) : List<String>
        {
            parser.require(XmlPullParser.START_TAG, null, "list");
            val entries = ArrayList<String>();
            while(parser.next() != XmlPullParser.END_TAG)
            {
                if(parser.eventType != XmlPullParser.START_TAG)
                    continue;
                when(parser.name)
                {
                    "entry" -> {
                        val text = parse_brtext(parser, "entry", false).first;
                        val text2 = text.trim();
                        entries.add(text2);
                    }
                    else -> xml_skip(parser);
                }
            }

            return entries;
        }
        fun parse_hypertext(parser : XmlPullParser, id : String) : Pair<String, List<flashcard_span>>
        {
            parser.require(XmlPullParser.START_TAG, null, id);
            val text = StringBuilder();
            val spans = ArrayList<flashcard_span>();
            var nl = true;
            while(parser.next() != XmlPullParser.END_TAG)
            {
                if(parser.eventType == XmlPullParser.TEXT) {
                    if(parser.text.isEmpty())
                        continue;
                    text.append(trim_newlines(parser.text, nl).let { nl = it.second; it.first });
                }
                else if(parser.eventType == XmlPullParser.START_TAG)
                {
                    when(parser.name)
                    {
                        "br" -> {
                            xml_skip(parser);
                            val trimmed = text.trimEnd {
                                it.isWhitespace() && it != '\n'
                            }.toString() + "\n";
                            text.clear();
                            text.append(trimmed);
                            nl = true;
                        };
                        "maths" -> {
                            val str = xml_read_tag(parser, "maths");
                            val parsed = flashcard_deck_maths.parse_maths_text(str);

                            val start = text.length;
                            val dat = flashcard_maths_op.serialise(parsed);
                            text.append("m");
                            val end = text.length;
                            spans.add(flashcard_span(start, end, span_type.FLASHCARD_SPAN_MATHS, dat));

                            for(op in parsed)
                                Log.println(Log.DEBUG, "dbg", "$op");
                        }
                        "list" -> {
                            var ordered = false;
                            val bprops = parser.getAttributeValue(null, "ordered");
                            if(bprops != null) ordered = bprops == "true";

                            val res = parse_list(parser);
                            if(res.isEmpty())
                                continue;
                            val startl = text.length;
                            if(!nl)
                            {
                                val trimmed = text.trimEnd {
                                    it.isWhitespace() && it != '\n'
                                }.toString() + "\n";
                                text.clear();
                                text.append(trimmed);
                            }
                            val sp = spans.size;
                            res.forEachIndexed { index, item ->
                                val start = text.length;
                                text.append(item);
                                val end = text.length;
                                text.append("\n");

                                spans.add(flashcard_span(start, end, span_type.FLASHCARD_SPAN_POINT, ""));
                            }
                            val endl = text.length;
                            for(i in sp until spans.size)
                                spans[i].data = "$ordered;${i-sp};$startl;$endl";
                            nl = true;
                        }
                        "style" -> {
                            var bold = false; var italic = false;
                            val bprops = parser.getAttributeValue(null, "bold");
                            if(bprops != null) bold = bprops == "true";

                            val iprops = parser.getAttributeValue(null, "italic");
                            if(iprops != null) italic = iprops == "true";

                            val start = text.length;
                            val (dtext, nl2) = parse_brtext(parser, "style", nl);
                            nl = nl2;
                            text.append(dtext);
                            val end = text.trimEnd {it.isWhitespace() && it != '\n'}.length.coerceAtLeast(start);

                            spans.add(flashcard_span(start, end, span_type.FLASHCARD_SPAN_STYLE, "$bold;$italic"));
                        }
                        "image" -> {
                            var width = 0; var height = 0;

                            val wprops = parser.getAttributeValue(null, "width");
                            if(wprops != null) width = wprops.toIntOrNull() ?: 0;

                            val hprops = parser.getAttributeValue(null, "height");
                            if(hprops != null) height = hprops.toIntOrNull() ?: 0;

                            val img_id = xml_read_tag(parser, "image").trim();
                            val start = text.length;
                            text.append("i");
                            val end = text.length;
                            spans.add(flashcard_span(start, end, span_type.FLASHCARD_SPAN_IMAGE, "$width;$height;$img_id"));
                        }
                        else -> xml_skip(parser);
                    }
                }
            }
            val text3 = text.toString();
            val text2 = text3.trimEnd {
                it.isWhitespace() && it != '\n'
            };
            return text2 to spans.toList();
        }
        fun parse_flashcard(parser : XmlPullParser) : flashcard_entry?
        {
            parser.require(XmlPullParser.START_TAG, null, "flashcard");
            var ques : Pair<String, List<flashcard_span>>? = null;
            var ques_centred = false;
            var ans : Pair<String, List<flashcard_span>>? = null;
            var ans_centred = false;
            while(parser.next() != XmlPullParser.END_TAG)
            {
                if(parser.eventType != XmlPullParser.START_TAG)
                    continue;
                when(parser.name)
                {
                    "question" -> {
                        val centred = parser.getAttributeValue(null, "centred");
                        if(centred != null) ques_centred = centred == "true";
                        ques = parse_hypertext(parser, "question")
                    };
                    "answer" -> {
                        val centred = parser.getAttributeValue(null, "centred");
                        if(centred != null) ans_centred = centred == "true";
                        ans = parse_hypertext(parser, "answer")
                    };
                    else -> xml_skip(parser);
                }
            }
            if(ans == null || ques == null)
                return null;
            return flashcard_entry(ques.first, ans.first, ans_centred, ques_centred, -1, flashcard_id("", -1), -1, ques.second, ans.second);
        }
        fun parse_flashcards(parser : XmlPullParser) : ArrayList<flashcard_entry>
        {
            parser.require(XmlPullParser.START_TAG, null, "flashcards");
            val entries = ArrayList<flashcard_entry>();

            while(parser.next() != XmlPullParser.END_TAG)
            {
                if(parser.eventType != XmlPullParser.START_TAG)
                    continue;
                when(parser.name)
                {
                    "flashcard" -> {
                        val p = parse_flashcard(parser) ?: continue;
                        entries.add(p);
                    }
                    else -> xml_skip(parser);
                }
            }
            return entries;
        }
        fun parse_resources(parser : XmlPullParser) : Hashtable<String, String>
        {
            parser.require(XmlPullParser.START_TAG, null, "resources");
            val resources : Hashtable<String, String> = Hashtable();

            while(parser.next() != XmlPullParser.END_TAG)
            {
                if(parser.eventType != XmlPullParser.START_TAG)
                    continue;
                when(parser.name)
                {
                    "resource" -> {
                        val id = parser.getAttributeValue(null, "id") ?: "default";
                        val data = Xml.newSerializer();
                        val out = StringWriter();
                        data.setOutput(out);

                        var di = 1;
                        while(di > 0)
                        {
                            val ev = parser.next();
                            when(ev)
                            {
                                XmlPullParser.START_TAG -> {
                                    data.startTag(null, parser.name);

                                    for(i in 0 until parser.attributeCount)
                                    {
                                        val v = parser.getAttributeValue(i);
                                        val n = parser.getAttributeName(i);
                                        data.attribute(null, n, v);
                                    }
                                    di++;
                                }

                                XmlPullParser.TEXT -> {
                                    data.text(parser.text);
                                }

                                XmlPullParser.END_TAG -> {
                                    di--;
                                    if(di>0)
                                        data.endTag(null, parser.name);
                                }
                            }
                        }

                        data.flush();

                        val svg = out.toString();

                        Log.println(Log.DEBUG, "svg", "$svg");

                        resources[id] = svg;
                    }
                    else -> xml_skip(parser);
                }
            }

            return resources;
        }
        fun serialise_svg(data : XmlSerializer, svg : String)
        {
            val is_ = svg.byteInputStream();
            is_.use {
                val parser = Xml.newPullParser();
                parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                parser.setInput(is_, null)

                while(parser.next() != XmlPullParser.END_DOCUMENT)
                {
                    when(parser.eventType)
                    {
                        XmlPullParser.START_TAG -> {
                            data.startTag(null, parser.name);

                            for(i in 0 until parser.attributeCount)
                            {
                                val v = parser.getAttributeValue(i);
                                val n = parser.getAttributeName(i);
                                data.attribute(null, n, v);
                            }
                        }

                        XmlPullParser.TEXT -> {
                            data.text(parser.text);
                        }

                        XmlPullParser.END_TAG -> {
                            data.endTag(null, parser.name);
                        }
                    }
                }
            }
        }
        fun serialise_brtext(data : XmlSerializer, text : String, next : Triple<Int, String, flashcard_span?>?)
        {
            val act = text.split("\n");
            for(aci in act.indices)
            {
                if((aci + 1) >= act.size)
                    data.text(act[aci]);
                else
                {
                    data.text(act[aci]);
                    if(next?.third != null && next.third!!.type == span_type.FLASHCARD_SPAN_POINT && act[aci + 1].isEmpty() && (aci + 2) >= act.size)
                        continue;
                    data.startTag(null, "br");
                    data.text("");
                    data.endTag(null, "br");
                }
            }
        }
        fun serialise_hypertext(data : XmlSerializer, text : String, spans : List<flashcard_span>)
        {
            val text_splits : ArrayList<Triple<Int, String, flashcard_span?>> = ArrayList();
            text_splits.add(Triple(0, text, null));

            for(span in spans)
            {
                var encompass : Triple<Int, String, flashcard_span?>? = null;
                for(ts in text_splits)
                {
                    if(ts.first > span.start_idx)
                        continue;
                    if((ts.first+ts.second.length) < span.end_idx)
                        continue;
                    encompass = ts;
                    text_splits.remove(ts);
                    break;
                }
                if(encompass == null)
                    continue;

                val es = encompass.first;
                val estr = encompass.second;
                val ee = encompass.first + estr.length;
                val espan = encompass.third;

                val a1l = span.start_idx - es;
                if(a1l > 0)
                    text_splits.add(Triple(es, estr.substring(0, a1l), espan));
                text_splits.add(Triple(span.start_idx, estr.substring(span.start_idx-es, span.end_idx-es), span));
                val a3l = ee - span.end_idx;
                if(a3l > 0)
                    text_splits.add(Triple(span.end_idx, estr.substring(span.end_idx-es, ee-es), espan));
            }
            text_splits.sortWith { triple, triple1 -> triple.first - triple1.first };

            var in_list = false;
            var list_end = 0;
            var skip_n = 0;

            text_splits.forEachIndexed { index, text ->
                if(text.third == null)
                {
                    val drop_n = skip_n;
                    skip_n = 0;
                    serialise_brtext(data, text.second.drop(drop_n), text_splits.getOrNull(index+1));
                    return@forEachIndexed;
                }
                val span = text.third!!;
                when(span.type) {
                    span_type.FLASHCARD_SPAN_POINT -> {
                        if(!in_list)
                        {
                            data.startTag(null, "list");
                            in_list = true;
                            var dr = span.data.split(";");
                            list_end = dr[3].toInt();
                            val ordered = dr[0] == "true";
                            if(ordered) data.attribute(null, "ordered", "true");
                        }
                        data.startTag(null, "entry");

                        serialise_brtext(data, text.second.trim(), null);

                        data.endTag(null, "entry");
                        if((span.end_idx+1) >= list_end) {
                            data.endTag(null, "list");
                            in_list = false;
                            skip_n = 1;
                        }
                    }
                    span_type.FLASHCARD_SPAN_STYLE -> {
                        data.startTag(null, "style");
                        val dat = span.data.split(";");
                        val italic = dat[1] == "true";
                        val bold = dat[0] == "true";
                        if(bold)
                            data.attribute(null, "bold", "true");
                        if(italic)
                            data.attribute(null, "italic", "true");
                        serialise_brtext(data, text.second, null);
                        //data.text(text.second);
                        data.endTag(null, "style");
                    }
                    span_type.FLASHCARD_SPAN_IMAGE -> {
                        data.startTag(null, "image");
                        val dat = span.data.split(";");
                        val width = dat[0];
                        val height = dat[1];
                        val ident = dat[2];

                        data.attribute(null, "width", width);
                        data.attribute(null, "height", height);

                        data.text(ident);

                        data.endTag(null, "image");
                    }

                    span_type.FLASHCARD_SPAN_MATHS -> {
                        data.startTag(null, "maths");
                        val dat = flashcard_maths_op.deserialise(span.data);

                        val str = flashcard_deck_maths.serialise_ops(dat);
                        data.text(str);

                        data.endTag(null, "maths");
                    }
                }
            }
        }
        fun serialise_deck(deck: flashcard_deck) : String
        {
            val data = Xml.newSerializer();
            val out = StringWriter();
            data.setOutput(out);

            data.startTag(null, "deck");

            data.startTag(null, "name");
            data.text(deck.deck_name);
            data.endTag(null, "name");

            data.startTag(null, "description");
            data.text(deck.deck_desc);
            data.endTag(null, "description");

            data.startTag(null, "flashcards");

            for(card in deck.deck_cards.list)
            {
                data.startTag(null, "flashcard");

                data.startTag(null, "question");
                if(card.question_centred)
                    data.attribute(null, "centred", "true");
                serialise_hypertext(data, card.question, card.qcard_spans);
                data.endTag(null, "question");

                data.startTag(null, "answer");
                if(card.answer_centred)
                    data.attribute(null, "centred", "true");
                serialise_hypertext(data, card.answer, card.acard_spans);
                data.endTag(null, "answer");

                data.endTag(null, "flashcard");
            }

            data.endTag(null, "flashcards");

            data.startTag(null, "resources");
            for(kv in deck.svg_resources.list)
            {
                data.startTag(null, "resource");
                data.attribute(null, "id", kv.key);

                serialise_svg(data, kv.value);

                data.endTag(null, "resource");
            }
            data.endTag(null, "resources");

            data.endTag(null, "deck");
            data.flush();

            return out.toString();
        }
        fun parse_flashcard_deck(xml : String) : flashcard_deck
        {
            val deck : flashcard_deck;
            val is_ = xml.byteInputStream();
            is_.use {
                val parser = Xml.newPullParser();
                parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                parser.setInput(is_, null)
                parser.nextTag();

                parser.require(XmlPullParser.START_TAG, null, "deck");

                var resources : Hashtable<String, String> = Hashtable();
                var flashcards : ArrayList<flashcard_entry> = ArrayList();
                var deck_name = "";
                var deck_desc = "";
                while (parser.next() != XmlPullParser.END_TAG) {
                    if (parser.eventType != XmlPullParser.START_TAG)
                        continue;

                    when(parser.name)
                    {
                        "name" -> deck_name = xml_read_tag(parser, "name").trim();
                        "description" -> deck_desc = xml_read_tag(parser, "description").split("\n").joinToString("\n") { it.trim() }.trim();
                        "flashcards" -> flashcards.addAll(parse_flashcards(parser));
                        "resources" -> {
                            val res = parse_resources(parser);
                            for(kv in res.keys.zip(res.values))
                            {
                                val k = kv.first;
                                val v = kv.second;
                                resources[k] = v;
                            }
                        }
                        else -> xml_skip(parser);
                    }
                }
                flashcards.forEachIndexed { index, entry ->
                    entry.id = flashcard_id(deck_name, index);
                }
                deck = flashcard_deck(
                    deck_name, deck_desc, flashcard_list(flashcards.toList()), false, emptyList(),
                    svg_resource_list(resources.toMap())
                );
            }
            return deck;
        }
    }
}
// funny spelling lol
val special_busses = arrayOf(
    "424", "24", "425", "601", "602", "603", "604", "605", "609",
    "606", "607", "608", "618", "610", "611", "612", "613", "622",
    "614", "615", "616", "617", "619", "620", "621", "623", "624",
    "625", "626", "627", "628", "630", "631", "632",
);
class base94
{
    companion object {
        var timetable_atlas = "\"#%&'()*+,-./0123456789:<=>?ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]_`abcdefghijklmnopqrstuvwxyz{|}";
        var ascii_atlas = "!\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~";
        fun encode(ba : ByteArray, restricted : Boolean = false) : String
        {
            if(ba.isEmpty()) return if(restricted) timetable_atlas[0].toString() else ascii_atlas[0].toString();
            val r = if(restricted) timetable_atlas else ascii_atlas;
            var output = StringBuilder();

            val bac : ByteArray = byteArrayOf(0x0) + ba

            var bi : BigInteger = BigInteger(bac);
            var sz = BigInteger("${r.length}");
            var zr = BigInteger("0");
            while(bi!=zr)
            {
                var id = (bi % sz).intValueExact().absoluteValue;
                output.append(r[id]);
                bi /= sz;
            }
            return output.toString();
        }
        fun decode(str : String, restricted : Boolean = false) : ByteArray
        {
            val alphabet = if(restricted) timetable_atlas else ascii_atlas;
            if(str.isEmpty()) return byteArrayOf();

            // Decode in 8-character radix-94 chunks. Eight base-94 digits fit
            // safely in a signed Long, substantially reducing the number of
            // large BigInteger allocations while preserving the exact format.
            val radix = BigInteger.valueOf(alphabet.length.toLong());
            val powers = Array(9) { n -> radix.pow(n) };
            var value = BigInteger.ZERO;
            var end = str.length;

            // The established FocusFinder format stores Base94 digits in
            // little-endian order: the final character is the most significant
            // digit in the original decode loop. Process chunks from right to
            // left to preserve that exact ordering.
            while(end > 0)
            {
                val count = minOf(8, end);
                val start = end - count;
                var chunkValue = 0L;
                for(j in end - 1 downTo start)
                {
                    val digit = alphabet.indexOf(str[j]);
                    if(digit < 0) throw IllegalArgumentException("Invalid Base94 character")
                    chunkValue = chunkValue * alphabet.length + digit;
                }
                value = value.multiply(powers[count]).add(BigInteger.valueOf(chunkValue));
                end = start;
            }

            val bytes = value.toByteArray();
            return if(bytes.isNotEmpty() && bytes[0].toInt() == 0) bytes.copyOfRange(1, bytes.size) else bytes;
        }
    }
}
private const val clock_prefs_name = "focusfinder_widget";
private const val clock_24h_key = "time_24h";
/** True when times are shown as 13:05, false when shown as 1:05 (no AM/PM). */
fun use_24h_time(ctx : Context) : Boolean =
    ctx.getSharedPreferences(clock_prefs_name, Context.MODE_PRIVATE).getBoolean(clock_24h_key, true)
fun set_24h_time(ctx : Context, use_24h : Boolean)
{
    ctx.getSharedPreferences(clock_prefs_name, Context.MODE_PRIVATE).edit().putBoolean(clock_24h_key, use_24h).apply();
}
/** Display-only clock format. Serialised timetable data always stays HH:mm. */
fun format_clock(ctx : Context, cal : GregorianCalendar) : String
{
    val pattern = if(use_24h_time(ctx)) "HH:mm" else "h:mm";
    return SimpleDateFormat(pattern, Locale.getDefault()).format(cal.time);
}
fun gregorians_today() : Long
{
    return create_gregorian().timeInMillis / 1000 / 60 / 60 / 24;
}
fun create_gregorian() : GregorianCalendar
{
    val gc = GregorianCalendar(Locale.UK);
    //gc.firstDayOfWeek = Calendar.MONDAY;
    return gc;
}
class timetable_event : Parcelable, Serializable
{
    constructor(parcel: Parcel)
    {
        time_start = ParcelCompat.readSerializable(parcel, GregorianCalendar::class.java.classLoader, GregorianCalendar::class.java)!!;
        time_end = ParcelCompat.readSerializable(parcel, GregorianCalendar::class.java.classLoader, GregorianCalendar::class.java)!!;
        title = parcel.readString()!!;
        room = parcel.readString()!!;
        staff = parcel.readString()!!;
        type = parcel.readString()!!;
        if(title == "Study Period" || title == "Personal Development")
            free = true;
    }
    override fun describeContents(): Int {
        return 0;
    }

    override fun writeToParcel(p0: Parcel, p1: Int) {
        p0.writeSerializable(time_start);
        p0.writeSerializable(time_end);
        p0.writeString(title);
        p0.writeString(room);
        p0.writeString(staff);
        p0.writeString(type);
    }
    companion object CREATOR: Parcelable.Creator<timetable_event?> {
        override fun createFromParcel(source: Parcel): timetable_event {
            return timetable_event(source)
        }

        override fun newArray(size: Int): Array<timetable_event?> {
            return arrayOfNulls<timetable_event>(size)
        }
        private const val serialVersionUID: Long = 8032419426076562023;
    }
    var free = false;
    var time_start : GregorianCalendar = create_gregorian();
    var time_end : GregorianCalendar = create_gregorian();
    var title = "";
    var room = "";
    var staff = "";
    var type = "";
    constructor(ts : GregorianCalendar, te : GregorianCalendar, ti : String, ro : String, st : String, typ : String)
    {
        type = typ;
        time_start = ts;
        time_end = te;
        title = ti;
        room = ro;
        staff = st;
        if(title == "Study Period" || title == "Personal Development")
            free = true;
    }
    fun compare(other : timetable_event?) : Boolean
    {
        if(other == null) return false;
        if(other.title != title) return false;
        if(other.staff != staff) return false;
        if(other.time_start != time_start) return false;
        if(other.time_end != time_end) return false;
        if(other.room != room) return false;
        if(other.type != type) return false;
        return true;
    }
    fun clone() : timetable_event
    {
        return timetable_event(time_start.clone() as GregorianCalendar, time_end.clone() as GregorianCalendar, title, room, staff, type);
    }
}
fun greg_change_week(orig : GregorianCalendar, nw : GregorianCalendar) : GregorianCalendar
{
    val dy = orig.get(Calendar.DAY_OF_WEEK);
    val mi = orig.get(Calendar.MINUTE);
    val hr = orig.get(Calendar.HOUR_OF_DAY);
    val ss = orig.get(Calendar.SECOND);
    val ms = orig.get(Calendar.MILLISECOND);

    orig.timeInMillis = nw.timeInMillis;
    orig.set(Calendar.DAY_OF_WEEK, dy);
    orig.set(Calendar.MINUTE, mi);
    orig.set(Calendar.HOUR_OF_DAY, hr);
    orig.set(Calendar.SECOND, ss);
    orig.set(Calendar.MILLISECOND, ms);
    return orig;
}
fun form_terminators(s : String) : String
{
    return s;
}
fun split_terminator(s : String) : List<String>
{
    return s.split('@');
}
class timetable_day : Parcelable, Serializable
{
    constructor(parcel : Parcel)
    {
        day_of_week = parcel.readInt();
        day_id = ParcelCompat.readSerializable(parcel, GregorianCalendar::class.java.classLoader, GregorianCalendar::class.java)!!;
        for(i in 0 until 10)
            events[i] = ParcelCompat.readParcelable(parcel, timetable_event::class.java.classLoader, timetable_event::class.java);
    }

    override fun describeContents(): Int {
        return 0;
    }

    override fun writeToParcel(p0: Parcel, p1: Int) {
        p0.writeInt(day_of_week);
        p0.writeSerializable(day_id);
        for(i in 0 until 10)
            p0.writeParcelable(events[i], p1);
    }
    companion object CREATOR: Parcelable.Creator<timetable_day?> {
        override fun createFromParcel(source: Parcel): timetable_day {
            return timetable_day(source)
        }

        override fun newArray(size: Int): Array<timetable_day?> {
            return arrayOfNulls<timetable_day>(size)
        }
        private const val serialVersionUID: Long = 5764519723183173952
        var desc_sdfmt = SimpleDateFormat("HH:mm");
    }
    var day_id : GregorianCalendar;
    var day_of_week : Int;
    var events = arrayOfNulls<timetable_event>(10);
    constructor(dow : Int)
    {
        day_of_week = dow;
        day_id = create_gregorian();
    }
    constructor(day : timetable_day, dow : Int)
    {
        day_of_week = dow;
        day_id = day.day_id;
        for(i in 0 until 10)
            events[i] = day.events[i]?.clone();
    }
    constructor(day : timetable_day, dow : Int, ns : GregorianCalendar)
    {
        day_of_week = dow;
        day_id = day.day_id;
        events.fill(null, 0,10);
        for(i in 0 until 10)
        {
            val ev = day.events[i]?.clone() ?: continue;
            ev.time_start = greg_change_week(ev.time_start, ns);
            ev.time_end = greg_change_week(ev.time_end, ns);
            events[i] = ev;
        }
    }
    fun set_day_id(di : GregorianCalendar)
    {
        day_id = di;
    }
    fun add_ev(ev : timetable_event?)
    {
        when(ev?.time_start?.get(Calendar.HOUR_OF_DAY))
        {
            8 -> {
                if(ev.time_start.get(Calendar.MINUTE) < 45 && ev.time_end.get(Calendar.HOUR_OF_DAY) == 8) {
                    events[0] = ev.clone()
                }
                else {
                    events[1] = ev.clone()
                };
            };
            10 -> events[2] = ev.clone();
            12 -> {
                if(ev.time_start.get(Calendar.MINUTE) < 45 && ev.time_end.get(Calendar.HOUR_OF_DAY) == 12) {
                    events[3] = ev.clone()
                }
                else {
                    events[4] = ev.clone()
                };
            };
            14 -> events[5] = ev.clone();
            16 -> events[6] = ev.clone();
            17 -> events[7] = ev.clone();
            18 -> events[8] = ev.clone();
            19 -> events[9] = ev.clone();
            else ->
            {
                return;
            }
        }
    }
    fun test_interpret_cmpr(s : String, prev : timetable_day?, dict : Array<String>, sdict : Array<String>, rdict : Array<String>)
    {
        if(s.isEmpty())
        {
            for(i in 0 until 10)
            {
                val td = prev?.events[i] ?: continue;
                add_ev(td.clone());
            }
            return;
        }
        var delta_ba : ByteArray = base94.decode(s.substring(0, 2), true);
        if(delta_ba.size == 1) delta_ba = byteArrayOf(0).plus(delta_ba);
        var delta = ByteBuffer.wrap(delta_ba).getShort().toInt();
        var list = s.drop(2).split(";");
        var ib = 0;
        for(kvi in 0 until 10)
        {
            if((delta and (1 shl kvi)) == 0) {
                val td = prev?.events[kvi];
                add_ev(td?.clone());
                continue;
            }
            val i = ib++;
            if(i >= list.size-1)
                break;
            var ev = list[i];

            try {
                if(ev.isEmpty())
                {
                    val td = prev?.events[kvi];
                    //events[i] = td?.clone();
                    add_ev(td?.clone());
                    continue;
                }
                if(ev[0] == 'd')
                    continue;
                var data = split_terminator(ev);
                //var data = ev.split("@");
                if(data.size == 1)
                {
                    val id = data[0];
                    val csc = base94.timetable_atlas.indexOf(id[1]);

                    var title = "Personal Development";
                    if((csc and 32) != 0)
                        title = "Study Period";

                    val time_start = prev?.events[kvi]?.time_start?.clone() as GregorianCalendar;
                    val time_end = prev.events[kvi]?.time_end?.clone() as GregorianCalendar;

                    add_ev(timetable_event(time_start, time_end, title, "—", "—", "s"));
                    continue;
                }

                val op = data[0];
                if(op[0] == 'q' || op[0] == 's')
                {
                    var title = "Personal Development";
                    if(op[0] == 's')
                        title = "Study Period";

                    var ts = data[1];
                    var te = data[2];

                    var tss = base94.timetable_atlas.indexOf(ts[0]).toString() + ":" + base94.timetable_atlas.indexOf(ts[1]).toString();

                    var tee = base94.timetable_atlas.indexOf(te[0]).toString() + ":" + base94.timetable_atlas.indexOf(te[1]).toString();

                    var ts_date = (desc_sdfmt.parse(tss));
                    var te_date = (desc_sdfmt.parse(tee));

                    var time_start = create_gregorian();
                    var time_end = create_gregorian();

                    time_start.time = ts_date!!;
                    time_end.time = te_date!!;

                    add_ev(timetable_event(time_start, time_end, title, "—", "—", "s"));
                    continue;
                }
                if(op[0] == 'n')
                {
                    val ts = data[1];
                    val te = data[2];

                    val title : String;
                    val staff : String;
                    val room : String;

                    val tlid = data[3];
                    val rid = data[4];

                    val evs = data[5];

                    val typ = data.getOrElse(6, {"n"});

                    var tss = base94.timetable_atlas.indexOf(ts[0]).toString() + ":" + base94.timetable_atlas.indexOf(ts[1]).toString();

                    var tee = base94.timetable_atlas.indexOf(te[0]).toString() + ":" + base94.timetable_atlas.indexOf(te[1]).toString();

                    var ts_date = (desc_sdfmt.parse(tss));
                    var te_date = (desc_sdfmt.parse(tee));

                    var time_start = create_gregorian();
                    var time_end = create_gregorian();

                    time_start.time = ts_date!!;
                    time_end.time = te_date!!;

                    if(tlid[0] == '$')
                        title = tlid.substring(1);
                    else
                    {
                        val idx = base94.timetable_atlas.indexOf(tlid[0]);
                        title = dict[idx];
                    }

                    if(rid[0] == '$')
                        room = rid.substring(1);
                    else
                    {
                        val idx = base94.timetable_atlas.indexOf(rid[0]);
                        room = rdict[idx];
                    }

                    if(evs[0] == '$')
                        staff = evs.substring(1);
                    else
                    {
                        val idx = base94.timetable_atlas.indexOf(evs[0]);
                        staff = sdict[idx];
                    }

                    add_ev(timetable_event(time_start, time_end, title, room, staff, typ));
                    continue;
                }

                var ki = 1;
                val cs = op[1];
                val csc = base94.timetable_atlas.indexOf(cs);

                val time_start : GregorianCalendar;
                if((csc and 1) != 0)
                {
                    val ts = data[ki++];
                    var tss = base94.timetable_atlas.indexOf(ts[0]).toString() + ":" + base94.timetable_atlas.indexOf(ts[1]).toString();
                    var ts_date = (desc_sdfmt.parse(tss));
                    time_start = create_gregorian();
                    time_start.time = ts_date!!;
                }
                else time_start = prev?.events[kvi]?.time_start?.clone() as GregorianCalendar;

                val time_end : GregorianCalendar;
                if((csc and 2) != 0)
                {
                    val ts = data[ki++];
                    var tss = base94.timetable_atlas.indexOf(ts[0]).toString() + ":" + base94.timetable_atlas.indexOf(ts[1]).toString();
                    var ts_date = (desc_sdfmt.parse(tss));
                    time_end = create_gregorian();
                    time_end.time = ts_date!!;
                }
                else time_end = prev?.events[kvi]?.time_end?.clone() as GregorianCalendar;

                if((csc and 32) != 0 || (csc and 64) != 0)
                {
                    var title = "Personal Development";
                    if((csc and 32) != 0)
                        title = "Study Period";
                    add_ev(timetable_event(time_start, time_end, title, "—", "—", "s"));
                    continue;
                }
                val title : String;
                if((csc and 4) != 0)
                {
                    val tlid = data[ki++];
                    if(tlid[0] == '$')
                        title = tlid.substring(1);
                    else
                    {
                        val idx = base94.timetable_atlas.indexOf(tlid[0]);
                        title = dict[idx];
                    }
                }
                else title = prev?.events[kvi]?.title!!;

                //if(title.contains("Aspire"))
                //    Log.println(Log.DEBUG, "rd", "${rdict.joinToString()}, ${title}, ${csc}, ${base94.timetable_atlas.indexOf(data[ki][0])}");
                val room : String;
                if((csc and 8) != 0)
                {
                    val tlid = data[ki++];
                    if(tlid[0] == '$')
                        room = tlid.substring(1);
                    else
                    {
                        val idx = base94.timetable_atlas.indexOf(tlid[0]);
                        room = rdict[idx];
                    }
                }
                else room = prev?.events[kvi]?.room!!;

                val staff : String;
                if((csc and 16) != 0)
                {
                    val tlid = data[ki++];
                    if(tlid[0] == '$')
                        staff = tlid.substring(1);
                    else
                    {
                        val idx = base94.timetable_atlas.indexOf(tlid[0]);
                        staff = sdict[idx];
                    }
                }
                else staff = prev?.events[kvi]?.staff!!;

                val typ : String;
                if(ki < data.size)
                {
                    val tlid = data[ki++];
                    typ = tlid;
                }
                else typ = prev?.events[kvi]?.type!!;

                add_ev(timetable_event(time_start, time_end, title, room, staff, typ));
            }
            catch(e : Exception)
            {
                Log.println(Log.DEBUG, "exc", "$e, ${e.printStackTrace()}");
            }
        }
    }
    fun test_describe_cmpr(prev : timetable_day?, dict : Array<String>, sdict : Array<String>, rdict : Array<String>, null_day : timetable_day?) : String
    {
        var se : String = "";
        if(prev == null)
        {
            var delta = 0b0;
            for(i in 0 until 10)
            {
                val ev = events[i] ?: continue;
                if(i in listOf(1, 2, 4, 5))
                {
                    if(ev.room != null_day?.events[i]?.room)
                        Log.println(Log.DEBUG, "nroom", "${i} nroom ${ev.room} ${null_day?.events[i]?.room}");
                    if(ev.time_start != null_day?.events[i]?.time_start)
                        Log.println(Log.DEBUG, "nst", "${i} nst ${ev.time_start.timeInMillis} ${null_day?.events[i]?.time_start?.timeInMillis}");
                    if(ev.time_end != null_day?.events[i]?.time_end)
                        Log.println(Log.DEBUG, "ned", "${i} ned");
                    if(ev.title != null_day?.events[i]?.title)
                        Log.println(Log.DEBUG, "ttk", "${i} ttl");
                    if(ev.staff != null_day?.events[i]?.staff)
                        Log.println(Log.DEBUG, "staff", "${i} staff ${ev.staff} ${null_day?.events[i]?.staff}");
                    if(ev.compare(null_day?.events[i]))
                        continue;
                }
                var str_b = desc_sdfmt.format(ev.time_start.getTime());
                var str_a = desc_sdfmt.format(ev.time_end.getTime());

                var sbl = str_b.split(':');
                var fstr_b = base94.timetable_atlas[sbl[0].toInt()] + "" + base94.timetable_atlas[sbl[1].toInt()];

                var sal = str_a.split(':');
                var fstr_a = base94.timetable_atlas[sal[0].toInt()] + "" + base94.timetable_atlas[sal[1].toInt()];

                val rm = rdict.indexOf(ev.room);
                val rid = if(rm >= 0) base94.timetable_atlas[rm] + "" else "$${ev.room}";

                val tl = dict.indexOf(ev.title);
                var tlid = if(tl >= 0) base94.timetable_atlas[tl] + "" else "$${ev.title}";

                val tid = sdict.indexOf(ev.staff);
                var evs = "$" + ev.staff
                if(tid >= 0)
                    evs = base94.timetable_atlas[tid] + "";

                val typ = if(ev.type != "n") "@${ev.type}" else "";

                var s : String;
                val modf = if(ev.title == "Personal Development") "q" else "s";
                if(ev.title == "Personal Development" || ev.title == "Study Period")
                    s = "$modf@${fstr_b}@${fstr_a};";
                else
                    s = "n@${fstr_b}@${fstr_a}@$tlid@$rid@$evs$typ;";
                se += form_terminators(s);
                delta = (delta) or (1 shl i);
            }
            Log.println(Log.DEBUG, "delta", "${delta} ${se}");
            if(delta == 0b0)
                return "";
            val enc = base94.encode(ByteBuffer.allocate(2).putShort(delta.toShort()).array(), true);
            if(enc.length == 1)
                se = enc + '"' + se;
            else
                se = enc + se;
        }
        else
        {
            var delta = 0b0;
            for(i in 0 until 10)
            {
                val pd = prev.events[i];
                val ev = events[i];
                if(ev == null)
                {
                    if(pd != null)
                    {
                        se += "d;"
                        delta = (delta) or (1 shl i);
                    }
                    continue;
                }

                var str_b = desc_sdfmt.format(ev.time_start.getTime());
                var str_a = desc_sdfmt.format(ev.time_end.getTime());

                var sbl = str_b.split(':');
                var fstr_b = base94.timetable_atlas[sbl[0].toInt()] + "" + base94.timetable_atlas[sbl[1].toInt()];

                var sal = str_a.split(':');
                var fstr_a = base94.timetable_atlas[sal[0].toInt()] + "" + base94.timetable_atlas[sal[1].toInt()];

                val tl = dict.indexOf(ev.title);
                var tlid = if(tl >= 0) base94.timetable_atlas[tl] + "" else "$${ev.title}";

                val rm = rdict.indexOf(ev.room);
                val rid = if(rm >= 0) base94.timetable_atlas[rm] + "" else "$${ev.room}";

                val typ = if(ev.type != "n") "@${ev.type}" else "";

                val tid = sdict.indexOf(ev.staff);
                var evs = "$" + ev.staff
                if(tid >= 0)
                    evs = base94.timetable_atlas[tid] + "";

                var s : String;
                if(pd == null)
                {
                    delta = delta or (1 shl i);
                    if(i in listOf(1, 2, 4, 5))
                    {
                        if(ev.compare(null_day?.events[i]))
                        {
                            se += "d;"
                            continue;
                        }
                    }
                    val modf = if(ev.title == "Personal Development") "q" else "s";
                    if(ev.title == "Personal Development" || ev.title == "Study Period")
                        s = "$modf@${fstr_b}@${fstr_a};";
                    else
                        s = "n@${fstr_b}@${fstr_a}@$tlid@$rid@$evs$typ;";
                }
                else
                {
                    var pstr_b = desc_sdfmt.format(pd.time_start.getTime());
                    var pstr_a = desc_sdfmt.format(pd.time_end.getTime());

                    var psbl = pstr_b.split(':');
                    var pfstr_b = base94.timetable_atlas[psbl[0].toInt()] + "" + base94.timetable_atlas[psbl[1].toInt()];

                    var psal = pstr_a.split(':');
                    var pfstr_a = base94.timetable_atlas[psal[0].toInt()] + "" + base94.timetable_atlas[psal[1].toInt()];

                    var data = Array(6, {""});
                    var ki = 0;
                    var cs = 0;
                    if(pfstr_b != fstr_b)
                    {
                        cs = cs or 1;
                        data[ki++] = pfstr_b;
                    }
                    if(pfstr_a != fstr_a)
                    {
                        cs = cs or 2;
                        data[ki++] = pfstr_a;
                    }
                    if(ev.title != pd.title && !ev.free)
                    {
                        cs = cs or 4;
                        data[ki++] = tlid;
                    }
                    if(ev.room != pd.room && !ev.free)
                    {
                        cs = cs or 8;
                        data[ki++] = rid;
                    }
                    if(ev.staff != pd.staff && !ev.free)
                    {
                        cs = cs or 16;
                        data[ki++] = evs;
                    }
                    if(ev.type != pd.type && !ev.free)
                        data[ki++] = ev.type;
                    if(ev.title == "Study Period" && pd.title != "Study Period")
                        cs = cs or 32;
                    if(ev.title == "Personal Development" && pd.title != "Personal Development")
                        cs = cs or 64;
                    if(ki == 5)
                    {
                        delta = delta or (1 shl i);
                        if(i in listOf(1, 2, 4, 5))
                        {
                            if(ev.compare(null_day?.events[i]))
                            {
                                se += "d;"
                                continue;
                            }
                        }
                        val modf = if(ev.title == "Personal Development") "q" else "s";
                        if(ev.title == "Personal Development" || ev.title == "Study Period")
                            s = "$modf@${fstr_b}@${fstr_a};";
                        else
                            s = "n@${fstr_b}@${fstr_a}@$tlid@$rid@$evs$typ;";
                    }
                    else {
                        val cs_c = base94.timetable_atlas[cs];
                        var res = "";
                        for (j in 0 until ki)
                            res += "@${data[j]}";
                        if (res != "" || cs != 0)
                            res = "c$cs_c$res;";
                        s = res;
                        if(s.isNotEmpty())
                        {
                            delta = delta or (1 shl i);
                            if(i in listOf(1, 2, 4, 5))
                            {
                                if(ev.compare(null_day?.events[i]) && s.length >= 2)
                                {
                                    se += "d;"
                                    continue;
                                }
                            }
                        }
                    }
                }
                se += form_terminators(s);
            }
            Log.println(Log.DEBUG, "delta", "${delta} ${se}");
            if(delta == 0b0)
                return "";
            val enc = base94.encode(ByteBuffer.allocate(2).putShort(delta.toShort()).array(), true);
            if(enc.length == 1)
                se = enc + '"' + se;
            else
                se = enc + se;
        }
        return se;
    }
    fun describe_cmpr() : String
    {
        val atlas = "!\"#$%&'()*+,-./0123456789:<=>?ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]_`abcdefghijklmnopqrstuvwxyz{|}~";
        var se : String = "";
        for(i in 0 until 10)
        {
            var ev = events[i] ?: continue;
            var str_b = desc_sdfmt.format(ev.time_start.getTime());
            var str_a = desc_sdfmt.format(ev.time_end.getTime());

            var sbl = str_b.split(':');
            var fstr_b = atlas[sbl[0].toInt()] + "" + atlas[sbl[1].toInt()];

            var sal = str_a.split(':');
            var fstr_a = atlas[sal[0].toInt()] + "" + atlas[sal[1].toInt()];

            var s : String;
            if(ev.title == "Personal Development" || ev.title == "Study Period")
                s = "${fstr_b}@${fstr_a}@${ev.title};";
            else
                s = "${fstr_b}@${fstr_a}@${ev.title}@${ev.room}@${ev.staff};";
            se += s;
        }
        return se;
    }
    fun interpret_cmpr(s : String)
    {
        val atlas = "!\"#$%&'()*+,-./0123456789:<=>?ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]_`abcdefghijklmnopqrstuvwxyz{|}~";
        var list = s.split(";");
        for(i in 0 until list.size)
        {
            var ev = list[i];

            try {

                var data = ev.split("@");

                var ts = data[0];
                var te = data[1];
                var title = data[2];

                var room : String;
                var staff : String;
                if(title == "Personal Development" || title == "Study Period")
                {
                    room = "—";
                    staff = "—";
                }
                else
                {
                    room = data[3];
                    staff = data[4];
                }

                var tss = atlas.indexOf(ts[0]).toString() + ":" + atlas.indexOf(ts[1]).toString();

                var tee = atlas.indexOf(te[0]).toString() + ":" + atlas.indexOf(te[1]).toString();

                Log.println(Log.DEBUG, "tss, tee", "$tss, $tee");

                var ts_date = (desc_sdfmt.parse(tss));
                var te_date = (desc_sdfmt.parse(tee));

                Log.println(Log.DEBUG, "2 tss, tee", "${desc_sdfmt.format(ts_date!!)}, ${desc_sdfmt.format(te_date!!)}");

                var time_start = create_gregorian();
                var time_end = create_gregorian();

                time_start.time = ts_date!!;
                time_end.time = te_date!!;

                add_ev(timetable_event(time_start, time_end, title, room, staff, "n"));
            }
            catch(e : Exception)
            {

            }
        }
    }
    fun describe() : String
    {
        var se : String = "";
        for(i in 0 until 10)
        {
            var ev = events[i] ?: continue;
            var str_b = desc_sdfmt.format(ev.time_start.getTime());
            var str_a = desc_sdfmt.format(ev.time_end.getTime());
            var s = "${str_b}@${str_a}@${ev.title}@${ev.room}@${ev.staff}@${ev.type};";
            se += s;
        }
        return se;
    }
    fun interpret(s : String)
    {
        var list = s.split(";");
        for(i in 0 until list.size)
        {
            var ev = list[i];

            try {

                var data = ev.split("@");

                var ts = data[0];
                var te = data[1];
                var title = data[2];
                var room = data[3];
                var staff = data[4];
                var type = data[5];

                var ts_date = (desc_sdfmt.parse(ts));
                var te_date = (desc_sdfmt.parse(te));

                var time_start = create_gregorian();
                var time_end = create_gregorian();

                time_start.time = ts_date!!;
                time_end.time = te_date!!;

                add_ev(timetable_event(time_start, time_end, title, room, staff, type));
            }
            catch(e : Exception)
            {

            }
        }
    }
}
@Entity
data class week_day
(
    @PrimaryKey val week_day : Int,
    @ColumnInfo val week_day_data : String,
)
data class week_day_list
(
    var day_list : List<week_day>,
)
@Entity
data class week_cached
(
    @ColumnInfo val week_id : Int,
    @ColumnInfo val day_cached : Long,
    @ColumnInfo val name : String,
    @ColumnInfo val is_main : Boolean,
    @ColumnInfo val week_days : week_day_list,
    @ColumnInfo val week_starts : List<String>,
    @ColumnInfo val progress_lessons : List<focus_progress_lesson>,
)
{
    @PrimaryKey(autoGenerate = true) var cache_id : Int = 0;
}
enum class span_type
{
    FLASHCARD_SPAN_IMAGE,
    FLASHCARD_SPAN_STYLE,
    FLASHCARD_SPAN_POINT,
    FLASHCARD_SPAN_MATHS,
}
data class flashcard_span(
    val start_idx : Int,
    val end_idx : Int,
    val type : span_type,
    var data : String,
);
data class flashcard_entry(
    val question : String,
    val answer : String,
    val answer_centred : Boolean,
    val question_centred : Boolean,
    var sdeck_id : Int,
    var id : flashcard_id,
    var done_last : Long,
    val qcard_spans : List<flashcard_span>,
    val acard_spans : List<flashcard_span>,
)

data class flashcard_stats(
    var cf_1_cnt : Int,
    var cf_2_cnt : Int,
    var cf_3_cnt : Int,
    var cf_4_cnt : Int,
    var cf_5_cnt : Int,
    var done : Int,
    val today : Long,
    var time : Long,
);
data class flashcard_list(
    val list : List<flashcard_entry>
);
data class svg_resource_list(
    val list : Map<String, String>
);
data class flashcard_stack(
    val stack_id : Int,
    val cards : ArrayList<flashcard_id>
);
data class flashcard_stacks(
    val stacks : List<flashcard_stack>
);
data class flashcard_id(
    val deck_name : String,
    val card_entry : Int,
);
// ---------------------------------------------------------------------------
// Flashcard deck creator support
// ---------------------------------------------------------------------------
/** Inline picture inside a card editor. The picture itself lives in the deck's SVG resources under res_id. */
class card_image_span(d : android.graphics.drawable.Drawable, val res_id : String) :
    android.text.style.ImageSpan(d, android.text.style.ImageSpan.ALIGN_BOTTOM)
/** Inline maths expression (maths DSL source) inside a card editor, drawn as a small chip. */
class card_maths_span(val source : String, val data : String) : android.text.style.ReplacementSpan()
{
    private val label : String = if(source.trim().length > 28) source.trim().take(27) + "…" else source.trim();
    override fun getSize(paint : Paint, text : CharSequence?, start : Int, end : Int, fm : Paint.FontMetricsInt?) : Int
        = (paint.measureText("∑ " + label) + paint.textSize).toInt();
    override fun draw(canvas : Canvas, text : CharSequence?, start : Int, end : Int, x : Float, top : Int, y : Int, bottom : Int, paint : Paint)
    {
        val w = paint.measureText("∑ " + label) + paint.textSize;
        val bg = Paint(paint);
        bg.color = 0x33808080;
        canvas.drawRoundRect(RectF(x, top.toFloat(), x + w, bottom.toFloat()), 12f, 12f, bg);
        canvas.drawText("∑ " + label, x + paint.textSize / 2f, y.toFloat(), paint);
    }
}
/** Paragraph marker for bullet / numbered lists in a card editor. */
class card_list_span(val ordered : Boolean, val margin : Int) : android.text.style.LeadingMarginSpan
{
    override fun getLeadingMargin(first : Boolean) : Int = margin;
    override fun drawLeadingMargin(c : Canvas, p : Paint, x : Int, dir : Int, top : Int, baseline : Int, bottom : Int,
                                   text : CharSequence, start : Int, end : Int, first : Boolean, layout : android.text.Layout?)
    {
        if(!first) return;
        var label = "•";
        if(ordered && text is Spanned)
        {
            var n = 1;
            var ps = start;
            while(ps > 0)
            {
                var q = ps - 1;
                while(q > 0 && text[q - 1] != '\n') q--;
                if(card_list_kind(text, q) != 2) break;
                n++;
                ps = q;
            }
            label = "$n.";
        }
        c.drawText(label, x + dir * margin * 0.15f, baseline.toFloat(), p);
    }
}
/** 0 = normal paragraph, 1 = bullet item, 2 = numbered item, for the paragraph starting at ps. */
fun card_list_kind(text : Spanned, ps : Int) : Int
{
    for(sp in text.getSpans(0, text.length, card_list_span::class.java))
    {
        if(text.getSpanStart(sp) <= ps && text.getSpanEnd(sp) > ps)
            return if(sp.ordered) 2 else 1;
    }
    return 0;
}
/** Bit 1 = bold, bit 2 = italic, for the character at i. */
fun card_style_flags(text : Spanned, i : Int) : Int
{
    var f = 0;
    for(sp in text.getSpans(i, i + 1, StyleSpan::class.java))
        f = f or (sp.style and 3);
    return f;
}
data class built_rich_text(val text : String, val spans : List<flashcard_span>, val images : Set<String>)
/**
 * Converts an editor's contents into the deck format: plain text plus STYLE / POINT / IMAGE / MATHS spans,
 * laid out exactly the way flashcard_deck_xml.parse_hypertext produces them.
 */
fun build_rich_text(ed : Spanned) : built_rich_text
{
    val src = ed.toString();
    data class para(val start : Int, val end : Int, val list : Int);
    val paras = ArrayList<para>();
    var ps = 0;
    while(true)
    {
        val nl = src.indexOf('\n', ps);
        val pe = if(nl < 0) src.length else nl;
        paras.add(para(ps, pe, card_list_kind(ed, ps)));
        if(nl < 0) break;
        ps = nl + 1;
    }
    fun blank(q : para) = src.substring(q.start, q.end).isBlank();
    var first = 0;
    var last = paras.size - 1;
    while(first <= last && paras[first].list == 0 && blank(paras[first])) first++;
    while(last >= first && blank(paras[last])) last--;
    val kept = ArrayList<para>();
    for(i in first..last)
        if(!(paras[i].list != 0 && blank(paras[i]))) kept.add(paras[i]);
    if(kept.isEmpty()) return built_rich_text("", emptyList(), emptySet());

    data class item(val start : Int, val end : Int, val ordered : Boolean);
    val out = StringBuilder();
    val flags = ArrayList<Int>();
    val spans = ArrayList<flashcard_span>();
    val images = HashSet<String>();
    val groups = ArrayList<ArrayList<item>>();
    var cur : ArrayList<item>? = null;
    var cur_kind = 0;

    for((idx, q) in kept.withIndex())
    {
        var a = q.start;
        var b = q.end;
        while(a < b && src[a].isWhitespace()) a++;
        while(b > a && src[b - 1].isWhitespace()) b--;
        val out_start = out.length;
        for(i in a until b)
        {
            val ch = src[i];
            if(ch == '\uFFFC')
            {
                if(q.list != 0) continue;
                val img = ed.getSpans(i, i + 1, card_image_span::class.java).firstOrNull();
                val mth = ed.getSpans(i, i + 1, card_maths_span::class.java).firstOrNull();
                if(img != null)
                {
                    spans.add(flashcard_span(out.length, out.length + 1, span_type.FLASHCARD_SPAN_IMAGE, "0;0;${img.res_id}"));
                    images.add(img.res_id);
                    out.append('i'); flags.add(0);
                }
                else if(mth != null)
                {
                    spans.add(flashcard_span(out.length, out.length + 1, span_type.FLASHCARD_SPAN_MATHS, mth.data));
                    out.append('m'); flags.add(0);
                }
                continue;
            }
            out.append(ch);
            flags.add(if(q.list == 0) card_style_flags(ed, i) else 0);
        }
        val out_end = out.length;
        if(q.list != 0)
        {
            if(cur == null || cur_kind != q.list)
            {
                cur = ArrayList();
                groups.add(cur);
                cur_kind = q.list;
            }
            cur.add(item(out_start, out_end, q.list == 2));
        }
        else
        {
            cur = null;
            cur_kind = 0;
        }
        if(q.list != 0 || idx < kept.size - 1)
        {
            out.append('\n');
            flags.add(0);
        }
    }

    for(g in groups)
    {
        val startl = g.first().start;
        val endl = g.last().end + 1;
        for((n, entry) in g.withIndex())
            spans.add(flashcard_span(entry.start, entry.end, span_type.FLASHCARD_SPAN_POINT, "${entry.ordered};$n;$startl;$endl"));
    }

    // bold / italic runs, never including newlines, placeholders or edge spaces
    var i = 0;
    while(i < flags.size)
    {
        val f = flags[i];
        if(f == 0 || out[i] == '\n') { i++; continue; }
        var j = i;
        while(j < flags.size && flags[j] == f && out[j] != '\n') j++;
        var a = i;
        var b = j;
        while(a < b && out[a] == ' ') a++;
        while(b > a && out[b - 1] == ' ') b--;
        if(b > a)
            spans.add(flashcard_span(a, b, span_type.FLASHCARD_SPAN_STYLE, "${(f and 1) != 0};${(f and 2) != 0}"));
        i = j;
    }
    spans.sortBy { it.start_idx };
    return built_rich_text(out.toString(), spans.toList(), images);
}
/** Renders an SVG resource (as stored in a deck) to a drawable no wider than max_w pixels. */
fun svg_resource_to_drawable(res : android.content.res.Resources, svg_text : String, max_w : Int) : android.graphics.drawable.Drawable?
{
    return try {
        val svg = com.caverock.androidsvg.SVG.getFromString(svg_text);
        var w = svg.documentWidth;
        var h = svg.documentHeight;
        if(w <= 0f || h <= 0f)
        {
            val vb = svg.documentViewBox;
            if(vb != null) { w = vb.width(); h = vb.height(); }
            else { w = 300f; h = 300f; }
        }
        val scale = minOf(1f, max_w.toFloat() / w, 4096f / h);
        val bw = (w * scale).toInt().coerceAtLeast(1);
        val bh = (h * scale).toInt().coerceAtLeast(1);
        val bmp = android.graphics.Bitmap.createBitmap(bw, bh, android.graphics.Bitmap.Config.ARGB_8888);
        svg.renderToCanvas(Canvas(bmp), RectF(0f, 0f, bw.toFloat(), bh.toFloat()));
        val d = android.graphics.drawable.BitmapDrawable(res, bmp);
        d.setBounds(0, 0, bw, bh);
        d
    } catch(e : Exception) {
        Log.e("svg", "Unable to render image resource", e);
        null
    }
}
data class card_image_data(val svg : String, val thumb : android.graphics.Bitmap)

/** True when url is https and its host is exactly `host` (a plain contains() check can be spoofed). */
fun url_host_is(url : String?, host : String) : Boolean
{
    if(url == null) return false;
    val parsed = url.toUri();
    return parsed.scheme == "https" && parsed.host == host;
}
/** Reads at most max_chars characters; throws if the source is larger (guards against huge or hostile files). */
fun java.io.InputStream.read_text_limited(max_chars : Int) : String
{
    val reader = bufferedReader(Charsets.UTF_8);
    val out = StringBuilder();
    val buf = CharArray(8192);
    while(true)
    {
        val n = reader.read(buf);
        if(n < 0) break;
        out.append(buf, 0, n);
        if(out.length > max_chars) throw IllegalStateException("File is too large");
    }
    return out.toString();
}
/** ObjectInputStream that only accepts platform and app classes, so a tampered widget cache can't instantiate arbitrary types. */
class cache_object_input_stream(stream : java.io.InputStream) : java.io.ObjectInputStream(stream)
{
    private val allowed = listOf("io.github.shorttuxgit.focusfinder.", "java.", "kotlin.", "libcore.", "android.icu.", "sun.util.calendar.");
    override fun resolveClass(desc : java.io.ObjectStreamClass) : Class<*>
    {
        var name = desc.name;
        while(name.startsWith("[")) name = name.substring(1);
        if(name.startsWith("L") && name.endsWith(";")) name = name.substring(1, name.length - 1);
        if(name.length > 1 && allowed.none { name.startsWith(it) })
            throw java.io.InvalidClassException(desc.name, "Class is not allowed in the timetable cache");
        return super.resolveClass(desc);
    }
}
/** Decodes the timetable cache written by update_widgets(); returns null if it is missing or invalid. */
fun read_timetable_cache(stored : String?) : List<timetable_day?>?
{
    if(stored == null) return null;
    return try {
        val bytes = Gson().fromJson(stored, ByteArray::class.java);
        cache_object_input_stream(java.io.ByteArrayInputStream(bytes)).use { ois ->
            @Suppress("UNCHECKED_CAST")
            ois.readObject() as List<timetable_day?>
        }
    } catch(e : Exception) {
        Log.e("widget", "Ignoring unreadable timetable cache", e);
        null
    }
}

/** Deck file name used by both apps: letters, digits, "_" and "-" only, spaces become "_", at most 60 characters. */
fun deck_file_slug(name : String) : String
{
    val cleaned = name.replace(Regex("[^\\p{L}\\p{N}_\\- ]+"), "").trim().replace(' ', '_').take(60);
    return cleaned.ifEmpty { "deck" };
}
/** `name`, or `name (2)`, `name (3)`... when a deck with that name (ignoring case) already exists. */
fun unique_deck_name(name : String, taken : Collection<String>) : String
{
    val lowered = taken.map { it.lowercase() }.toSet();
    if(name.lowercase() !in lowered) return name;
    var n = 2;
    while("$name ($n)".lowercase() in lowered) n++;
    return "$name ($n)";
}
/** Copy of the deck under a new name, with the card ids rebuilt for that name. */
fun deck_with_name(deck : flashcard_deck, new_name : String) : flashcard_deck
{
    if(new_name == deck.deck_name) return deck;
    val cards = deck.deck_cards.list.mapIndexed { i, card -> card.copy(id = flashcard_id(new_name, i)) };
    return deck.copy(deck_name = new_name, deck_cards = flashcard_list(cards));
}

/** JavaScript string literal (quotes, backslashes, newlines and $ all safely escaped). */
fun js_quote(value : String) : String = org.json.JSONObject.quote(value)

/** Clicks the "sign in with Google" button on the Focus login page. */
fun google_login_button_js() : String = """
(function() {
  var el = document.getElementsByClassName("group relative flex w-full items-center justify-center gap-3 rounded-xl border border-gray-200 bg-gray-50 px-4 py-3 text-sm font-medium text-gray-700 shadow-xs transition-all duration-200 hover:border-gray-300 hover:bg-white focus:outline-none focus-visible:ring-2 focus-visible:ring-primary-500 focus-visible:ring-offset-2")[0];
  if (!el) {
    var all = document.querySelectorAll("a,button");
    for (var i = 0; i < all.length; i++) {
      if (/google/i.test((all[i].textContent || "") + (all[i].href || ""))) { el = all[i]; break; }
    }
  }
  if (el) el.click();
})();
"""

/** Picks the saved account on Google's account chooser. */
fun google_account_chooser_js(username : String) : String = """
(function() {
  var user = __USER__.toLowerCase();
  var d = document.querySelectorAll("div[data-button-type='multipleChoiceIdentifier'], [data-identifier]");
  for (var i = 0; i < d.length; i++) {
    var id = (d[i].getAttribute("data-identifier") || "").toLowerCase();
    if (id == user) { d[i].click(); break; }
  }
})();
""".replace("__USER__", js_quote(username))

/**
 * Types the saved email / password into Google's sign-in pages.
 * Runs once per page, waits for the real (visible) field instead of relying on keyboard focus,
 * fires the input events Google's page listens for, and never submits the password more than twice.
 */
fun google_signin_js(username : String, password : String) : String = """
(function() {
  if (window.__ffSignin) return;
  window.__ffSignin = true;
  var USER = __USER__;
  var PASS = __PASS__;
  function visible(el) {
    return !!el && !el.disabled && el.offsetParent !== null && el.getClientRects().length > 0;
  }
  function setValue(el, v) {
    var setter = Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, "value").set;
    el.focus();
    setter.call(el, v);
    el.dispatchEvent(new Event("input", { bubbles: true }));
    el.dispatchEvent(new Event("change", { bubbles: true }));
  }
  function clickNext(kind) {
    var b = document.querySelector("#" + kind + "Next button") || document.querySelector("#" + kind + "Next");
    if (!b) {
      var buttons = document.querySelectorAll("button");
      for (var i = 0; i < buttons.length; i++) {
        if ((buttons[i].textContent || "").trim() == "Next") { b = buttons[i]; break; }
      }
    }
    if (b) b.click();
  }
  var confirmDone = false;
  var continueDone = false;
  var userDone = false;
  var tries = 0;
  function step() {
    tries++;
    if (tries > 60) return;
    var pw = document.querySelector("input[type='password']:not([name='hiddenPassword']):not([aria-hidden='true'])");
    if (visible(pw)) {
      var n = parseInt(window.localStorage.getItem("ff_pw_attempts") || "0");
      if (n >= 2) return;
      window.localStorage.setItem("ff_pw_attempts", String(n + 1));
      setValue(pw, PASS);
      setTimeout(function() { clickNext("password"); }, 400);
      return;
    }
    if (/confirmidentifier/.test(window.location.href) && !confirmDone) {
      confirmDone = true;
      clickNext("identifier");
    }
    var id = document.querySelector("input#identifierId, input[name='identifier'], input[type='email']");
    if (visible(id) && !userDone) {
      userDone = true;
      setValue(id, USER);
      setTimeout(function() { clickNext("identifier"); }, 400);
    }
    if (!continueDone && !visible(id)) {
      var fields = document.querySelectorAll("input:not([type='hidden']):not([type='checkbox']):not([type='radio'])");
      var anyField = false;
      for (var f = 0; f < fields.length; f++) { if (visible(fields[f])) { anyField = true; break; } }
      if (!anyField) {
        var cands = document.querySelectorAll("button, [role='button'], input[type='submit'], a");
        for (var c = 0; c < cands.length; c++) {
          var label = (cands[c].textContent || cands[c].value || "").trim();
          if (/^continue$/i.test(label) && visible(cands[c])) {
            var clicks = parseInt(window.localStorage.getItem("ff_continue_clicks") || "0");
            if (clicks >= 3) break;
            window.localStorage.setItem("ff_continue_clicks", String(clicks + 1));
            continueDone = true;
            cands[c].click();
            break;
          }
        }
      }
    }
    setTimeout(step, 500);
  }
  step();
})();
""".replace("__USER__", js_quote(username)).replace("__PASS__", js_quote(password))

@Entity
data class flashcard_deck(
    @PrimaryKey var deck_name : String,
    @ColumnInfo var deck_desc : String,
    @ColumnInfo var deck_cards : flashcard_list,
    @ColumnInfo var in_sdeck : Boolean,
    @ColumnInfo var week_data : List<flashcard_stats>,
    @ColumnInfo var svg_resources : svg_resource_list,
);
class flashcard_converter
{
    @TypeConverter
    fun stats_list_to_string(sl : List<flashcard_stats>) : String = sl.joinToString("$") {
        "${it.cf_1_cnt}!${it.cf_2_cnt}!${it.cf_3_cnt}!${it.cf_4_cnt}!${it.cf_5_cnt}!${it.done}!${it.today}!${it.time}"
    };
    @TypeConverter
    fun string_to_stats_list(s : String) : List<flashcard_stats> = s.split("$").filter { it.isNotEmpty() }.map {
        val sf = it.split('!');
        flashcard_stats(sf[0].toInt(), sf[1].toInt(), sf[2].toInt(), sf[3].toInt(), sf[4].toInt(), sf[5].toInt(),sf[6].toLong(), sf[7].toLong());
    }
    @TypeConverter
    fun flashcard_list_to_json(fl : flashcard_list) : String = Gson().toJson(fl);
    @TypeConverter
    fun json_to_flashcard_list(str : String) : flashcard_list = Gson().fromJson(str, flashcard_list::class.java);
    @TypeConverter
    fun svg_resource_list_to_json(ls : svg_resource_list) : String = Gson().toJson(ls);
    @TypeConverter
    fun json_to_svg_resource_list(str : String) : svg_resource_list = Gson().fromJson(str, svg_resource_list::class.java);
}
class week_list_converter
{
    @TypeConverter
    fun week_list_to_json(wlist : week_day_list): String = Gson().toJson(wlist)
    @TypeConverter
    fun json_to_week_list(str : String): week_day_list = Gson().fromJson(str,week_day_list::class.java)
}

class string_list_converter
{
    @TypeConverter
    fun string_list_to_string(wl : List<String>): String = wl.joinToString("`");
    @TypeConverter
    fun string_to_string_list(str : String) : List<String> = str.split('`');
}

class progress_converters
{
    @TypeConverter
    fun fpl_to_string(fpl : List<focus_progress_lesson>) : String = fpl.joinToString("$") {
        it.lesson_name + "~" + it.grading_id + "~" + fpe_to_string(it.exams);
    }

    @TypeConverter
    fun fpe_to_string(fpe : List<focus_progress_exam>) : String = fpe.joinToString("~") {
        it.exam_name + "^" + it.exam_year + "^" + it.ttg + "^" + it.commit + "^" + it.grade + "^" + it.commit_tbl + "^" + it.grade_tbl + "^" + it.ttg_tbl
    };

    @TypeConverter
    fun string_to_fpe(fpe : String) : List<focus_progress_exam> = fpe.split("~").filter { it.isNotEmpty() }.map {
        val a = it.split("^");
        focus_progress_exam(a[0], a[1], a[4], a[6], a[2], a[7], a[3], a[5]);
    }

    @TypeConverter
    fun string_to_fpl(fpl : String) : List<focus_progress_lesson> = fpl.split("$").filter { it.isNotEmpty() }.map {
        val a = it.split("~");
        val b = a.drop(2).joinToString("~");

        val c = focus_progress_lesson(a[0], a[1].toInt());
        string_to_fpe(b).forEach {
            c.add_exam(it)
        };
        c;
    }
}

@Dao
interface week_dao
{
    @Query("SELECT * FROM week_cached")
    fun get_all() : LiveData<List<week_cached>>;
    @Query("SELECT * FROM week_cached WHERE week_id IN (:week_ids)")
    fun get_by_week(week_ids : IntArray) : List<week_cached>;
    @Query("SELECT * FROM flashcard_deck")
    fun get_all_flashcards() : LiveData<List<flashcard_deck>>;

    @Insert
    suspend fun insert_week(vararg week_days : week_cached);
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert_decks(vararg decks : flashcard_deck);

    @Delete
    suspend fun delete_week(week_day : week_cached);
    @Query("DELETE FROM week_cached")
    suspend fun delete_all();
    @Query("DELETE FROM week_cached WHERE name = :name AND is_main = 0")
    suspend fun delete_of(name : String);
    /**
     * Replace a friend's saved timetable as one database operation.
     * This prevents a delete/insert race from leaving the friend missing.
     */
    @Transaction
    suspend fun replace_friend(friend : week_cached) {
        delete_of(friend.name);
        insert_week(friend);
    }
    @Query("DELETE FROM flashcard_deck WHERE deck_name = :deck_name")
    suspend fun delete_deck(deck_name : String);
}
const val current_version = 30;
var delete_flashcard_prefs = false;
var on_delete : (() -> Unit)? = null;
data class db_chng(val version : Int, val wc_change : Boolean, val fd_change : Boolean)
{
    fun migration() : Migration
    {
        val m = object : Migration(version, version+1) {
            override fun migrate(db: SupportSQLiteDatabase) {
                if(wc_change) db.delete("week_cached", null, null);
                if(fd_change) {
                    db.delete("flashcard_deck", null, null)
                    delete_flashcard_prefs = true;
                };
            }
        };
        return m;
    }
}
val changes_database = arrayOf(
    db_chng(26, false, true).migration(),
    db_chng(27, false, true).migration(),
    db_chng(28, false, true).migration(),
    // The news and transit features were removed: drop their tables but keep
    // every timetable and flashcard the user already has.
    object : Migration(29, 30) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("DROP TABLE IF EXISTS `bus_stop_ids`");
            db.execSQL("DROP TABLE IF EXISTS `news_article`");
        }
    },
)
@TypeConverters(value = [week_list_converter::class, string_list_converter::class, progress_converters::class, flashcard_converter::class])
@Database(entities = [week_cached::class, flashcard_deck::class], version = current_version, exportSchema = false)
abstract class week_database : RoomDatabase()
{
    abstract fun get_week_dao() : week_dao;
    companion object
    {
        @Volatile
        private var INSTANCE : week_database? = null;
        fun get_database(ctx : Context) : week_database
        {
            return INSTANCE ?: synchronized(this)
            {
                val instance = Room.databaseBuilder(
                    ctx.applicationContext,
                    week_database::class.java,
                    "week_database"
                ).addMigrations(migrations = changes_database).addCallback(object : RoomDatabase.Callback()
                {
                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        if(delete_flashcard_prefs)
                            on_delete?.invoke();
                    }
                }).fallbackToDestructiveMigration(false).build();
                INSTANCE = instance;
                instance;
            }
        }
    }
}

class week_repo(private val dao : week_dao)
{
    val weeks = dao.get_all();
    val flashcards = dao.get_all_flashcards();
    suspend fun insert(todo: week_cached) = dao.insert_week(todo);
    suspend fun insert_deck(deck : flashcard_deck) = dao.insert_decks(deck);
    suspend fun delete_all() = dao.delete_all();
    suspend fun delete_week(week : week_cached) = dao.delete_week(week);
    suspend fun delete_of(name : String) = dao.delete_of(name);
    suspend fun replace_friend(friend : week_cached) = dao.replace_friend(friend);
    suspend fun delete_deck(deck : String) = dao.delete_deck(deck);
}

class week_view(application: Application) : AndroidViewModel(application)
{
    private val caches : week_repo;
    val all_weeks : LiveData<List<week_cached>>
    val all_flashcards : LiveData<List<flashcard_deck>>;

    init
    {
        val dao = week_database.get_database(application).get_week_dao();
        caches = week_repo(dao);
        all_weeks = caches.weeks;
        all_flashcards = caches.flashcards;
    }

    fun insert(week : week_cached) = viewModelScope.launch {
        caches.insert(week);
    }
    fun insert_deck(deck : flashcard_deck) = viewModelScope.launch {
        caches.insert_deck(deck);
    }
    fun clear_all() = viewModelScope.launch {
        caches.delete_all()
    }
    fun delete(week : week_cached) = viewModelScope.launch {
        caches.delete_week(week);
    }
    fun delete_of(name : String) = viewModelScope.launch {
        caches.delete_of(name);
    }
    fun save_friend(friend : week_cached) = viewModelScope.launch {
        caches.replace_friend(friend);
    }
    fun delete_deck(deck : String) = viewModelScope.launch {
        caches.delete_deck(deck);
    }
}
abstract class timetable_adapter(val hf : Boolean, val ctx : Context, var filter_list : ArrayList<String> = ArrayList(), val infl : LayoutInflater = LayoutInflater.from(ctx)) :
    RecyclerView.Adapter<timetable_adapter.ViewHolder>()
{
    var is_free = false;
    var t_list : ArrayList<String> = ArrayList<String>();

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val vw = infl.inflate(R.layout.string_layout, parent, false);
        return ViewHolder(vw);
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val animal: String = (if(hf && !is_free) "With " else "") +  t_list[position] + if (hf && is_free) " has Free" else "";
        holder.tv.text = animal;
        if(!hf)
        {
            holder.tv.textSize = 20.0f;
            if(animal in special_busses)
                holder.tv.setBackgroundColor(get_colour_id(ctx, R.attr.p_material_primary_10));
            else
                holder.tv.setBackgroundColor(Color.TRANSPARENT);

            if(animal in filter_list)
                holder.tv.setBackgroundColor(get_colour_id(ctx, R.attr.p_material_tertiary_10));
        }
        holder.tv.setOnClickListener {
            on_item_click(position);
        }
    }

    override fun getItemCount(): Int {
        return t_list.size;
    }

    inner class ViewHolder : RecyclerView.ViewHolder {
        val tv : TextView;

        constructor(iv : View) : super(iv) {
            tv = iv.findViewById<TextView>(R.id.text_str);
        }
    }
    abstract fun on_item_click(item : Int);
}
abstract class flashcard_deck_list_adapter : RecyclerView.Adapter<flashcard_deck_list_adapter.ViewHolder>
{
    var infl : LayoutInflater;
    var ctx : Context;
    var decks : ArrayList<flashcard_deck>;
    var query : String;
    var query_list : ArrayList<Pair<flashcard_deck, Int>>;
    var oper : Int;
    //var arr : Array<timetable_event?> = emptyArray();
    //var act_arr : List<Pair<timetable_event, Int>> = emptyList();

    constructor(c : Context, d : ArrayList<flashcard_deck>, op : Int)
    {
        ctx = c;
        infl = LayoutInflater.from(ctx);
        decks = d;
        query_list = ArrayList();
        query = "";
        oper = op;
    }
    fun change_card(idx : Int)
    {
        if(query == "")
        {
            super.notifyItemChanged(idx);
            return;
        }
        val opt = query_list.indexOfFirst {
            it.second == idx;
        }
        if(opt >= 0) {
            query_list[opt] = Pair(decks[idx], idx);
            query_list.removeAt(opt);
            super.notifyItemChanged(opt);
        }
    }
    fun deck_item_removed(idx : Int)
    {
        if(query == "")
        {
            super.notifyItemRemoved(idx);
            return;
        }
        val opt = query_list.indexOfFirst {
            it.second == idx;
        }
        if(opt >= 0) {
            query_list.removeAt(opt);
            super.notifyItemRemoved(opt);
        }
    }
    open fun delete_card(pos : Int)
    {

    };
    open fun modify_card(pos : Int)
    {

    };
    open fun select_card(pos : Int)
    {

    };
    fun update_query(q : String) {
        query = q
        if(query == "")
            query_list.clear();
        else
        {
            query_list = ArrayList(decks.mapIndexed { index, deck ->
                if(deck.deck_name.contains(query, ignoreCase = true))
                    Pair(deck, index);
                else
                    null;
            }.filterNotNull());
        }
        super.notifyDataSetChanged();
    };

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val vw = infl.inflate(R.layout.layout_flashcard_list, parent, false);
        return ViewHolder(vw);
    }
    fun do_op2(act_pos : Int, holder : ViewHolder) {
        holder.ll_op1.visibility = View.GONE;
        holder.ll_op2.visibility = View.VISIBLE;

        holder.select_button.setOnClickListener {
            select_card(act_pos);
        }
    }

    fun do_op1(act_pos : Int, deck : flashcard_deck, holder : ViewHolder)
    {
        holder.ll_op2.visibility = View.GONE;
        holder.ll_op1.visibility = View.VISIBLE;

        if(!deck.in_sdeck)
            holder.add_button.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, android.R.drawable.ic_input_add);
        else
            holder.add_button.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, android.R.drawable.ic_delete);

        holder.del_button.setOnClickListener {
            delete_card(act_pos);
        }
        holder.mod_button.setOnClickListener {
            modify_card(act_pos);
        }
        holder.add_button.setOnClickListener {
            select_card(act_pos);
        }
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val act_pos = if(query == "") position else query_list[position].second;
        val deck = if(query == "") decks[position] else query_list[position].first;
        holder.deck_name.text = deck.deck_name;
        holder.deck_cards.text = "Cards: ${deck.deck_cards.list.size}";
        holder.deck_desc.text = deck.deck_desc;

        when(oper)
        {
            1 -> do_op1(act_pos, deck, holder);
            2 -> do_op2(act_pos, holder);
        }
    }

    override fun getItemCount(): Int {
        return if(query == "") decks.size else query_list.size;
    }
    inner class ViewHolder : RecyclerView.ViewHolder {
        val deck_name : TextView;
        val deck_cards : TextView;
        val deck_desc : TextView;
        val del_button : AppCompatButton;
        val mod_button : AppCompatButton;
        val select_button : AppCompatButton;
        val add_button : AppCompatButton;
        val ll_op1 : LinearLayout;
        val ll_op2 : LinearLayout;

        constructor(iv : View) : super(iv) {
            deck_name = iv.findViewById<TextView>(R.id.deck_name);
            deck_cards = iv.findViewById<TextView>(R.id.deck_cards);
            deck_desc = iv.findViewById<TextView>(R.id.deck_desc);
            del_button = iv.findViewById<AppCompatButton>(R.id.deck_delete);
            mod_button = iv.findViewById<AppCompatButton>(R.id.deck_modify);
            ll_op1 = iv.findViewById<LinearLayout>(R.id.ll_op1);
            ll_op2 = iv.findViewById<LinearLayout>(R.id.ll_op2);
            select_button = iv.findViewById<AppCompatButton>(R.id.deck_choose);
            add_button = iv.findViewById<AppCompatButton>(R.id.deck_add);
        }
    }
}
class timetable_day_adapter : RecyclerView.Adapter<timetable_day_adapter.ViewHolder>
{
    var infl : LayoutInflater;
    var ctx : Context;
    data class timetable_view_event(val ev : timetable_event, val s : ArrayList<String>);
    //var arr : Array<timetable_event?> = emptyArray();
    //var act_arr : List<Pair<timetable_event, Int>> = emptyList();
    var act_arr : ArrayList<timetable_view_event> = ArrayList();
    var hide_friends = false;

    constructor(c : Context)
    {
        ctx = c;
        infl = LayoutInflater.from(ctx);
    }

    fun clear_day()
    {
        act_arr.clear();
    }

    fun set_day(ev : timetable_view_event, hf : Boolean)
    {
        hide_friends = hf;
        act_arr.add(ev);
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val vw = infl.inflate(R.layout.timetable_event_view, parent, false);
        return ViewHolder(vw);
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val entry = act_arr[position].ev;
        val s = act_arr[position].s;
        holder.tv.set_info(entry, s, !hide_friends);
    }

    override fun getItemCount(): Int {
        return act_arr.size;
    }
    inner class ViewHolder : RecyclerView.ViewHolder {
        val tv : timetable_view;
        //val bs_d_adapt : timetable_adapter;

        constructor(iv : View) : super(iv) {
            tv = timetable_view(iv.findViewById<TextView>(R.id.v1time), iv.findViewById<TextView>(R.id.v1room), iv.findViewById<TextView>(R.id.v1staff), iv.findViewById<TextView>(R.id.v1title), iv.findViewById<LinearLayout>(R.id.l1), iv.findViewById<RecyclerView>(R.id.rec1));
        }
    }
}
@ColorInt
fun get_colour_id(ctx : Context, attr : Int) : Int
{
    val tv = TypedValue();
    val th = ctx.theme;
    th.resolveAttribute(attr, tv, true);
    @ColorInt
    val colour : Int = tv.data;
    return colour;
}
class timetable_view
{
    var vtitle : TextView;
    var vroom : TextView;
    var vtime : TextView;
    var vstaff : TextView;
    var layout : LinearLayout;
    var rec : RecyclerView;
    var adapt : timetable_adapter;
    constructor(vt : TextView, vr : TextView, vs : TextView, vtl : TextView, l : LinearLayout, r : RecyclerView)
    {
        vstaff = vs;
        vtitle = vtl;
        vroom = vr;
        vtime = vt;
        layout = l;
        rec = r;
        adapt = object : timetable_adapter(true, rec.context) {
            override fun on_item_click(item : Int) {

            }
        };
        var ly : LinearLayoutManager = LinearLayoutManager(rec.context);
        rec.layoutManager = ly;
        rec.adapter = adapt;
    }
    fun set_info(ev: timetable_event, s : ArrayList<String>, v : Boolean)
    {
        val str_b = format_clock(rec.context, ev.time_start);
        val str_a = format_clock(rec.context, ev.time_end);
        vtime.text = "$str_b - $str_a";

        vroom.text = "room: ${ev.room}";
        vtitle.text = "${ev.title}";


        val cl = get_colour_id(rec.context, R.attr.p_material_primary_10);
        val cel = get_colour_id(rec.context, R.attr.p_material_tertiary_10);

        when(ev.type)
        {
            "s" -> {
                layout.background = GradientDrawable().apply {
                    setColor(cl)
                    cornerRadius = 14f * rec.resources.displayMetrics.density
                }
                vstaff.text = "type: free";
            };
            "e" -> {
                layout.background = GradientDrawable().apply {
                    setColor(cel)
                    cornerRadius = 14f * rec.resources.displayMetrics.density
                }
                vstaff.text = "type: exam";
            };
            else -> {
                layout.background = null
                vstaff.text = "staff: ${ev.staff}";
            };
        }

        if(!v || s.isEmpty())
        {
            rec.visibility = View.GONE;
        }
        else {

            //if (ev.title == "Study Period" || ev.title == "Personal Development") {
                rec.visibility = View.VISIBLE;
                adapt.is_free = ev.free;
                adapt.t_list.clear();
                adapt.t_list.addAll(s);

                Log.println(Log.DEBUG, "ma", "list $s, ${s.size}");

                adapt.notifyDataSetChanged();
            //} else {
            //    rec.visibility = View.GONE;
            //    val ln = adapt.t_list.count();
            //    adapt.t_list.clear();
            //    if (ln > 0)
            //        adapt.notifyItemRangeRemoved(0, ln);
            //}
        }
    }
}
class focus_inject
{
    var focus_m : focus_main;
    constructor(fm : focus_main)
    {
        focus_m = fm;
    }
    @JavascriptInterface
    fun handle_post(url : String, body : String, body_2 : String, data : ArrayList<focus_progress_lesson>)
    {
        if(!focus_m.webview_trusted_origin)
        {
            Log.println(Log.WARN, "dbg", "ignored data from an untrusted page");
            return;
        }
        Log.println(Log.DEBUG, "dbg", "got post from $url");
        focus_m.lbody = body;
        focus_m.lbody_2 = body_2;
        focus_m.progresses = data;
        focus_m.load_timetable();
    }
    @JavascriptInterface
    fun handle_user(user : String)
    {
        if(!focus_m.webview_trusted_origin)
            return;
        val ruser = user.replace('"', ' ');
        focus_m.person_name = ruser.trim().removePrefix("Welcome Back, ");
    }
}
abstract class rv_gesture_swipe : RecyclerView.OnItemTouchListener
{
    var gesture_detector : GestureDetector;

    constructor(ctx : Context)
    {
        gesture_detector = GestureDetector(ctx, GestureListener());
    }
    inner class GestureListener : GestureDetector.SimpleOnGestureListener()
    {
        override fun onDoubleTap(e: MotionEvent): Boolean {
            onDoubleClick(e);
            return true;
        }
        override fun onFling(
            e1: MotionEvent?,
            e2: MotionEvent,
            velocityX: Float,
            velocityY: Float
        ): Boolean {
            var result : Boolean = false;
            try
            {
                val diffY = e2.getY() - e1!!.getY()
                val diffX = e2.getX() - e1.getX()
                if (abs(diffX) > abs(diffY)) {
                    if (abs(diffX) > 100 && Math.abs(velocityX) > 100) {
                        if (diffX > 0) {
                            onSwipeRight()
                        } else {
                            onSwipeLeft()
                        }
                        result = true
                    }
                }
            }
            catch(e : Exception)
            {

            }
            return result;
        }
        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            onClick(e);
            return super.onSingleTapConfirmed(e)
        }
    }
    abstract fun onSwipeLeft();
    abstract fun onSwipeRight();
    abstract fun onDoubleClick(e : MotionEvent);
    abstract fun onClick(e : MotionEvent);
    override fun onInterceptTouchEvent(
        rv: RecyclerView,
        e: MotionEvent
    ): Boolean {
        return gesture_detector.onTouchEvent(e);
    }

    override fun onTouchEvent(
        rv: RecyclerView,
        e: MotionEvent
    ) {

    }

    override fun onRequestDisallowInterceptTouchEvent(disallowIntercept: Boolean) {

    }
}
abstract class scv_click : View.OnTouchListener
{
    var gesture_detector : GestureDetector;

    constructor(ctx : Context)
    {
        gesture_detector = GestureDetector(ctx, GestureListener());
    }

    override fun onTouch(p0: View, p1: MotionEvent): Boolean {
        return gesture_detector.onTouchEvent(p1);
    }
    inner class GestureListener : GestureDetector.SimpleOnGestureListener()
    {
        override fun onSingleTapUp(e: MotionEvent): Boolean {
            onClick();
            return true;
        }
    }
    abstract fun onClick();
}
abstract class gesture_swipe : View.OnTouchListener
{
    var gesture_detector : GestureDetector;

    constructor(ctx : Context)
    {
        gesture_detector = GestureDetector(ctx, GestureListener());
    }

    override fun onTouch(p0: View, p1: MotionEvent): Boolean {
        return gesture_detector.onTouchEvent(p1);
    }
    inner class GestureListener : GestureDetector.SimpleOnGestureListener()
    {
        override fun onDoubleTap(e: MotionEvent): Boolean {
            onDoubleClick(e);
            return true;
        }
        override fun onFling(
            e1: MotionEvent?,
            e2: MotionEvent,
            velocityX: Float,
            velocityY: Float
        ): Boolean {
            var result : Boolean = false;
            try
            {
                val diffY = e2.getY() - e1!!.getY()
                val diffX = e2.getX() - e1.getX()
                if (abs(diffX) > abs(diffY)) {
                    if (abs(diffX) > 100 && Math.abs(velocityX) > 100) {
                        if (diffX > 0) {
                            onSwipeRight()
                        } else {
                            onSwipeLeft()
                        }
                        result = true
                    }
                }
            }
            catch(e : Exception)
            {

            }
            return result;
        }
        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            onClick(e);
            return super.onSingleTapConfirmed(e)
        }
    }
    abstract fun onSwipeLeft();
    abstract fun onSwipeRight();
    abstract fun onDoubleClick(e : MotionEvent);
    abstract fun onClick(e : MotionEvent);
}
var current_share_name : String? = null;
var current_share : String? = null;
var current_nmsg : ByteArray? = null;
class focus_copy : ContentProvider()
{
    private val executor = Executors.newSingleThreadExecutor();
    var uri_matcher = UriMatcher(UriMatcher.NO_MATCH);
    override fun onCreate(): Boolean {
        uri_matcher.addURI("io.github.shorttuxgit.focusfinder", "*.fff", 0);
        uri_matcher.addURI("io.github.shorttuxgit.focusfinder", "thumb.png", 1);
        return true;
    }

    override fun openTypedAssetFile(
        uri: Uri,
        mimeTypeFilter: String,
        opts: Bundle?
    ): AssetFileDescriptor? {
        when(mimeTypeFilter)
        {
            "*/*", "text/plain" -> {
                val c_current_share = (current_share ?: return null).toByteArray(Charsets.UTF_8);
                val pcd : Array<ParcelFileDescriptor> = ParcelFileDescriptor.createPipe();
                val read_pcd = pcd[0];
                val write_pcd = pcd[1];
                executor.execute {
                    ParcelFileDescriptor.AutoCloseOutputStream(write_pcd).use { stream ->
                        stream.write(c_current_share);
                        stream.flush();
                    }
                }
                return AssetFileDescriptor(read_pcd, 0, c_current_share.size.toLong());
            }
            "image/*", "image/png" -> {
                val vec_res = VectorDrawableCompat.create(context!!.resources, R.drawable.launcher_ico, context!!.theme);
                val res = vec_res!!.toBitmap();
                Log.println(Log.DEBUG, "res", "res: $res");
                val bitmap_bytes = ByteArrayOutputStream()
                res.compress(Bitmap.CompressFormat.PNG, 100, bitmap_bytes)
                val b = bitmap_bytes.toByteArray()
                val pcd : Array<ParcelFileDescriptor> = ParcelFileDescriptor.createPipe();
                val read_pcd = pcd[0];
                val write_pcd = pcd[1];
                executor.execute {
                    ParcelFileDescriptor.AutoCloseOutputStream(write_pcd).use { stream ->
                        stream.write(b);
                        stream.flush();
                    }
                }
                Log.println(Log.DEBUG, "assets", "got AssetFileDescriptor");
                return AssetFileDescriptor(read_pcd, 0, b.size.toLong());
            }
            else -> {
                Log.println(Log.DEBUG, "unknown", "$uri, $mimeTypeFilter");
                return null;
            }
        }
    }

    override fun update(
        p0: Uri,
        p1: ContentValues?,
        p2: String?,
        p3: Array<out String?>?
    ): Int {
        return 0;
    }

    override fun query(
        p0: Uri,
        p1: Array<out String?>?,
        p2: String?,
        p3: Array<out String?>?,
        p4: String?
    ): Cursor? {
        val data : ByteArray;
        val name : String;
        when(uri_matcher.match(p0)) {
            0 -> {
                val c_current_share = current_share ?: return null;
                data = c_current_share.toByteArray();
                name = current_share_name!!;
                Log.println(Log.DEBUG, "matcq", "friend.fff $p0");
            }
            1 -> {
                val vec_res = VectorDrawableCompat.create(context!!.resources, R.drawable.launcher_ico, context!!.theme);
                val res = vec_res!!.toBitmap();
                val bitmap_bytes = ByteArrayOutputStream()
                res.compress(Bitmap.CompressFormat.PNG, 100, bitmap_bytes)
                val b = bitmap_bytes.toByteArray()
                data = b;
                name = "thumb.png";
                Log.println(Log.DEBUG, "matcq", "thumb.png $p0");
            }
            else -> {
                Log.println(Log.DEBUG, "matcq", "none $p0");
                return null;
            }
        }
        val columns = p1 ?: arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)
        val matrixCursor = MatrixCursor(columns)
        val row = matrixCursor.newRow()
        for(col in columns)
        {
            when(col)
            {
                OpenableColumns.DISPLAY_NAME -> row.add(OpenableColumns.DISPLAY_NAME, name);
                OpenableColumns.SIZE -> row.add(OpenableColumns.SIZE, data.size);
                MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI -> row.add(MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI, "content://io.github.shorttuxgit.focusfinder/thumb.png".toUri());
                "flags" -> row.add("flags", 0);
                else -> {
                    Log.println(Log.DEBUG, "recieved", "$col");
                    row.add(col, null);
                }
            }
        }
        return matrixCursor;
    }

    override fun delete(
        p0: Uri,
        p1: String?,
        p2: Array<out String?>?
    ): Int {
        return 0;
    }

    override fun getType(p0: Uri): String {
        when(uri_matcher.match(p0))
        {
            0 -> {
                Log.println(Log.DEBUG, "got1", "$p0 uri");
                return "text/plain"
            };
            1 -> {
                Log.println(Log.DEBUG, "got2", "$p0 uri");
                return "image/png"
            };
            else -> {
                Log.println(Log.DEBUG, "got3", "$p0 uri");
                return "application/octet-stream"
            };
        }
    }

    override fun insert(p0: Uri, p1: ContentValues?): Uri? {
        return null;
    }
}
class timetable_friend
{
    var week_starts = arrayOfNulls<GregorianCalendar>(2);
    var days = arrayOfNulls<timetable_day>(12);
    var person_name : String;
    var week_id : Int;
    var day_time : Long;

    constructor(name : String, wid : Int, dt : Long)
    {
        person_name = name;
        week_id = wid;
        day_time = dt;
    }
    fun serialise() : week_cached
    {
        val wslist = ArrayList<String>();
        for(i in 0 until 2)
        {
            val ws = week_starts[i]!!;
            val zdt = ws.toZonedDateTime();
            val s = DateTimeFormatter.ISO_INSTANT.format(zdt);
            wslist.add(s);
        }

        val wlist : week_day_list = week_day_list(emptyList());
        for(i in 0 until 12)
        {
            val day = this.days[i];
            val wd : week_day = week_day(i, day?.describe()!!);
            wlist.day_list += wd;
        }

        return week_cached(this.week_id, this.day_time, this.person_name, false, wlist, wslist.toList(), emptyList());
    }
}
class focus_nfc_reader(val act : focus_main) : NfcAdapter.ReaderCallback
{
    override fun onTagDiscovered(tag: Tag?) {
        Log.println(Log.DEBUG, "tag", "discovered");
        val ndef = Ndef.get(tag) ?: return;

        try
        {
            Log.println(Log.DEBUG, "tag", "connect");
            ndef.connect();
            val msize = ndef.maxSize;
            val msg = ndef.ndefMessage;
            Log.println(Log.DEBUG, "tag", "got message $msg, msize $msize");
            act.load_friend_week_msg(msg);
        } catch (e : Exception)
        {
            Log.println(Log.DEBUG, "err : ", "$e, ${e.printStackTrace()}, ${e.message}");
        }
        finally {
            ndef.close();
        }
    }
}
/*class focus_nfc_reader(val act : focus_main) : NfcAdapter.ReaderCallback
{
    val ack_data = nfc_sw.ok_sw;

    val focus_aid = "FA69420BEBAFCD".hexToByteArray();
    val select_apdu = nfc_select_apdu(
        0x0, 0x4, 0x0, (focus_aid.size).toByte(),
        focus_aid
    );

    override fun onTagDiscovered(tag: Tag?) {
        Log.println(Log.DEBUG, "tag", "discovered");
        val iso_dep = IsoDep.get(tag) ?: return;

        val id = iso_dep.tag.id;
        Log.println(Log.DEBUG, "iso", "tag id: ${id.toHexString()}");

        try
        {
            iso_dep.connect();
            val response : ByteArray = iso_dep.transceive(select_apdu.toByteArray());

            val resp = nfc_response.from_raw(response) ?: return;
            if(resp.sw_status == ack_data && resp.ba_data.size >= 2)
            {
                var data = byteArrayOf();
                val data_len = ByteBuffer.wrap(resp.ba_data).getShort();
                var off = 0x2.toShort();
                while(off < data_len) {
                    val data_left = (data_len - off).coerceAtMost(0xF0).toByte();
                    val readb_apdu_c = nfc_readb_apdu(0x0, off, data_left);
                    val response2 = iso_dep.transceive(readb_apdu_c.toByteArray());
                    val resp2 = nfc_response.from_raw(response2) ?: return;
                    if (resp2.sw_status == ack_data)
                        data = data.plus(resp2.ba_data);
                    else
                        return;
                    off = (off + 0xF0).toShort();
                }
                if(data.size == (data_len - 2))
                {
                    val str_data = data.toString(Charsets.UTF_8);
                    act.load_friend_week_data(str_data);
                }
            }
            //
        }
        catch (e : Exception)
        {

        }
    }

}*/
enum class nfc_instruction(val insn : Byte)
{
    select_insn(0xA4.toByte()),
    readb_insn(0xB0.toByte()),
}
class nfc_read_binary(
    val b_off : Short,
    b_le : Byte,
) : nfc_command(
    0x0, nfc_instruction.readb_insn.insn, ByteBuffer.allocate(2).putShort(b_off).array(),
    0, byteArrayOf(), b_le, false, false, true
)
{
    constructor(nfc_cmd: nfc_command) :
            this(ByteBuffer.wrap(nfc_cmd.ba_params).getShort(), nfc_cmd.b_le);
    override fun create_new_of(b : ByteArray) : nfc_read_binary?
    {
        val nreadb = super.create_new_of(b) ?: return null;
        val readb = nfc_read_binary(nreadb);
        return readb;
    }
};
class nfc_select_apdu(
    b_id : ByteArray,
) : nfc_command(
    0x0, nfc_instruction.select_insn.insn, byteArrayOf(0x4.toByte(), 0x0.toByte()), b_id.size.toByte(), b_id, 0x0,
    true, true, true
);
open class nfc_select_file(
    b_id : Short
) : nfc_command(
    0x0, nfc_instruction.select_insn.insn, byteArrayOf(0x0, 0xC), 0x2, ByteBuffer.allocate(2).putShort(b_id).array(), 0,
    true, true, false
)
class nfc_select_capc : nfc_select_file(0xE103.toShort());
class nfc_response(
    val ba_data : ByteArray,
    val sw_status : nfc_sw,
)
{
    fun toByteArray() : ByteArray
    {
        return ba_data.plus(sw_status.toByteArray());
    }
    companion object
    {
        fun from_raw(b : ByteArray) : nfc_response?
        {
            if(b.size < 2)
                return null;
            return nfc_response(b.copyOfRange(0, b.size-2), nfc_sw.create_from_response(b));
        }
    }
}
open class nfc_command(
    val b_class : Byte,
    val b_instr : Byte,
    val ba_params : ByteArray,
    val b_len : Byte,
    val ba_data : ByteArray,
    val b_le : Byte,

    val bl_len : Boolean,
    val bl_data : Boolean,
    val bl_le : Boolean,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as nfc_command

        if (b_class != other.b_class) return false
        if (b_instr != other.b_instr) return false
        if (!ba_params.contentEquals(other.ba_params)) return false
        if(bl_len != other.bl_len) return false;
        if(b_len != other.b_len && bl_len) return false;
        if(bl_data != other.bl_data) return false;
        if (!ba_data.contentEquals(other.ba_data) && bl_data) return false
        if(bl_le != other.bl_le) return false;
        if(b_le != other.b_le && bl_le) return false;

        return true
    }

    override fun hashCode(): Int {
        var result : Int = b_class.toInt()
        result = 31 * result + b_instr;
        result = 31 * result + ba_params.contentHashCode()
        if(bl_len)
            result = 31 * result + b_len
        if(bl_data)
            result = 31 * result + ba_data.contentHashCode()
        if(bl_le)
            result = 31 * result + b_le;
        return result
    }

    fun toByteArray() : ByteArray
    {
        var arr = byteArrayOf(b_class, b_instr);
        arr = arr.plus(ba_params);
        if(bl_len)
            arr = arr.plus(b_len);
        if(bl_data)
            arr = arr.plus(ba_data);
        if(bl_le)
            arr = arr.plus(b_le);
        return arr;
    }
    fun same_type(b : ByteArray) : Boolean
    {
        if(b.size < (ba_params.size + 2 + (if (bl_len) 1 else 0) + ba_data.size + (if (bl_le) 1 else 0)))
            return false;
        return b_class == b[0] && b_instr == b[1];
    }
    open fun create_new_of(b : ByteArray) : nfc_command?
    {
        if(b.size < (ba_params.size + 2 + (if (bl_len) 1 else 0) + ba_data.size + (if (bl_le) 1 else 0)))
            return null;

        var ba_parms = byteArrayOf();
        var off_ = 2;
        if(ba_params.size > 0)
        {
            ba_parms = b.copyOfRange(2, ba_params.size + 2);
            off_ = ba_params.size + 2;
        }
        var b_len = 0.toByte();
        var b_data = byteArrayOf();
        if(bl_len) {
            b_len = b[off_++];
            if(bl_data) {
                b_data = b.copyOfRange(off_, off_ + b_len.toUByte().toInt());
                off_ += b_len.toUByte().toInt();
            }
        }
        var b_le = 0.toByte();
        if(bl_le)
            b_le = b[off_++];
        return nfc_command(b[0], b[1], ba_parms, b_len, b_data, b_le, bl_len, bl_data, bl_le);
    }
};
class nfc_sw(val b_sw_1 : Byte, val b_sw_2 : Byte)
{
    fun toByteArray() : ByteArray
    {
        return byteArrayOf(b_sw_1, b_sw_2);
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as nfc_sw

        return (b_sw_1 == other.b_sw_1 && b_sw_2 == other.b_sw_2);
    }
    companion object
    {
        fun create_from_response(data : ByteArray) : nfc_sw
        {
            if(data.size < 2)
                return nfc_sw(0x0, 0x0);
            return nfc_sw(data[data.size - 2], data[data.size - 1]);
        }
        val unknown_sw = nfc_sw(0x0, 0x0);
        val ok_sw = nfc_sw(0x90.toByte(), 0x0);
    }

    override fun hashCode(): Int {
        var result = b_sw_1 + 0;
        result = 31 * result + b_sw_2
        return result
    }
}
class focus_nfc_service : HostApduService()
{
    val nak_data = nfc_sw.unknown_sw;
    val ack_data = nfc_sw.ok_sw;

    val ndef_aid = "D2760000850101".hexToByteArray();
    val select_apdu = nfc_select_apdu(ndef_aid);
    val select_capc = nfc_select_capc();
    val read_binary = nfc_read_binary(
        0x0, 0xF
    );
    val cc_file = byteArrayOf(
        0x0, 0xF,
        0x20,
        0x00.toByte(), 0xFF.toByte(),
        0x00.toByte(), 0xFF.toByte(),
        0x4,
        0x6,
        0xE1.toByte(), 0x04,
        0x7F.toByte(), 0xF0.toByte(),
        0x0,
        0xFF.toByte(),
    )
    val select_data = nfc_select_file(
      0xE104.toShort(),
    );
    var current_select = -1;
    override fun onDeactivated(p0: Int) {
        Log.println(Log.DEBUG, "tag", "deact ${p0}");
    }

    //override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    //    Log.println(Log.DEBUG, "onstart", "service start?");
    //    return Service.START_STICKY;
    //}

    override fun processCommandApdu(
        p0: ByteArray?,
        p1: Bundle?
    ): ByteArray {
        Log.println(Log.DEBUG, "apdu", "got $p0");
        if(p0 == null)
            return nak_data.toByteArray();
        Log.println(Log.DEBUG, "apdu", "is $current_nmsg");
        val data = current_nmsg ?: return nak_data.toByteArray();
        if(p0.contentEquals(select_apdu.toByteArray()))
        {
            Log.println(Log.DEBUG, "apdu", "select apdu");
            return ack_data.toByteArray();
            //val datal = data.length;
            //val datab = data.toByteArray().copyOf(0x100);
            //val resp = nfc_response(ByteBuffer.allocate(2).putShort((data.length + 2).toShort()).array(), ack_data);
            //return resp.toByteArray();
        }
        else if(p0.contentEquals(select_capc.toByteArray()))
        {
            Log.println(Log.DEBUG, "apdu", "select cap");
            current_select = 0;
            return ack_data.toByteArray();
        }
        else if(p0.contentEquals(read_binary.toByteArray()) && current_select == 0)
        {
            Log.println(Log.DEBUG, "apdu", "read cc");
            current_select = -1;
            val resp = nfc_response(cc_file, ack_data);
            return resp.toByteArray();
        }
        else if(p0.contentEquals(select_data.toByteArray()))
        {
            Log.println(Log.DEBUG, "apdu", "select data");
            current_select = 1;
            return ack_data.toByteArray();
        }
        else if(read_binary.same_type(p0) && current_select == 1)
        {
            val cmd = read_binary.create_new_of(p0) ?: return nak_data.toByteArray();
            val offl = cmd.b_off.toUShort().toInt();
            val datl = cmd.b_le.toUByte().toInt();

            Log.println(Log.DEBUG, "apdu", "read file data $offl => $datl");

            if (offl + datl > (data.size))
                return nak_data.toByteArray();
            val data_b = data.copyOfRange(offl, datl + offl);
            return nfc_response(data_b, ack_data).toByteArray();
        }
        else {
            Log.println(Log.DEBUG, "apdu", "unknown is ${p0.joinToString(transform = {
                b -> "0x%02x".format(b);
            })}, known ones are");
            Log.println(Log.DEBUG, "sadpu", "m ${select_apdu.toByteArray().joinToString(transform = {
                    b -> "0x%02x".format(b);
            })}")
            return nak_data.toByteArray();
        }
    }
}
data class focus_progress_lesson(
    var lesson_name : String,
    var grading_id : Int,
)
{
    val exams : ArrayList<focus_progress_exam> = ArrayList();
    fun add_exam(exam : focus_progress_exam)
    {
        exams.add(exam);
    }
    fun describe(dict : Array<String>, pdict : Array<String>) : String
    {
        var se = "";
        val tl = dict.indexOf(lesson_name);
        val tlid = if(tl >= 0) base94.timetable_atlas[tl] + ";" else "$${lesson_name};";
        se += tlid + "${base94.timetable_atlas[grading_id]};";

        for(exam in exams)
        {
            var s : String;

            s = "${base94.timetable_atlas[grade_id(grading_id, exam.grade)]}@${
                base94.timetable_atlas[grade_id(grading_id, exam.ttg)]
            }@${base94.timetable_atlas[commit_grades.indexOf(exam.commit)]}@";

            val eid = pdict.indexOf(exam.exam_name);
            val sid = if(eid < 0) "$${exam.exam_name}" else (base94.timetable_atlas[eid] + "");

            s = "$s$sid@";

            val yid = pdict.indexOf(exam.exam_year);
            val ysid = if(yid < 0) "$${exam.exam_year}" else (base94.timetable_atlas[yid] + "");
            s = "$s$ysid";

            if(exam.commit_tbl != exam.commit)
                s = "$s@c${exam.commit_tbl}";
            if(exam.ttg_tbl != exam.ttg)
                s = "$s@t${exam.ttg_tbl}";
            if(exam.grade_tbl != exam.grade)
                s = "$s@g${exam.grade_tbl}";

            s = "$s;";

            se += form_terminators(s);
        }

        return se;
    }

    companion object {
        val alvl_grades = arrayOf("A*", "A", "B", "C", "D", "E");
        val aslvl_grades = arrayOf("A", "B", "C", "D", "E");
        val voc_grades = arrayOf("D*", "D", "M", "P");
        val vocd_grades = arrayOf("D*D*", "D*D", "DD", "DM", "MM", "MP", "PP");
        val gcse_grades = arrayOf("9", "8", "7", "6", "5", "4", "3", "2", "1");
        val commit_grades = arrayOf("1*", "1", "2", "3");
        val mdata = arrayOf(
            -1,
            -1,
            -1,
            1,
            -1,
        );

        val grades = arrayOf(
            alvl_grades,
            voc_grades,
            gcse_grades,
            vocd_grades,
            aslvl_grades
        )
        fun valid_grade(id : Int, grade : String) : Boolean
        {
            if(grade == "U")
                return true;
            return grades[id].indexOf(grade) >= 0;
        }
        fun grade_id(id : Int, grade : String) : Int
        {
            return grades[id].indexOf(
                grade
            ).let {
                if(it >= 0) it else grades[id].size;
            }
        }
        fun grade_from_id(id : Int, grade_id : Int) : String
        {
            if(grade_id >= grades[id].size)
                return "U";
            else
                return grades[id][grade_id];
        }
        fun gid_from_max(mx : String) : Int
        {
            return grades.indexOfFirst {
                it[0] == mx;
            };
        }

        fun interpret(s : String, dict : Array<String>, pdict : Array<String>) : focus_progress_lesson
        {
            val ls = s.split(";");

            val lesson_name : String;
            val name = ls[0];
            if(name[0] == '$')
                lesson_name = name.substring(1);
            else
                lesson_name = dict[base94.timetable_atlas.indexOf(ls[0])];

            val gid = ls[1];
            val grading_id = base94.timetable_atlas.indexOf(gid[0]);

            val fpl = focus_progress_lesson(lesson_name, grading_id);

            for(v in ls.drop(2))
            {
                try {
                    val vals = split_terminator(v);
                    val grade =
                        grade_from_id(grading_id, base94.timetable_atlas.indexOf(vals[0][0]));
                    val ttg = grade_from_id(grading_id, base94.timetable_atlas.indexOf(vals[1][0]));
                    val commit = commit_grades[base94.timetable_atlas.indexOf(vals[2][0])];

                    val exam_name: String;
                    val exid = vals[3];
                    if (exid[0] == '$')
                        exam_name = exid.drop(1);
                    else
                        exam_name = pdict[base94.timetable_atlas.indexOf(exid[0])];

                    val exam_year: String;
                    val exyid = vals[4];
                    if (exyid[0] == '$')
                        exam_year = exyid.drop(1);
                    else
                        exam_year = pdict[base94.timetable_atlas.indexOf(exyid[0])];

                    var commit_tbl = commit;
                    var ttg_tbl = ttg;
                    var grade_tbl = grade;

                    for(v in vals.drop(5))
                    {
                        when(v[0]) {
                            'c' -> commit_tbl = v.drop(1);
                            't' -> ttg_tbl = v.drop(1);
                            'g' -> grade_tbl = v.drop(1);
                        }
                    }

                    fpl.add_exam(
                        focus_progress_exam(
                            exam_name, exam_year, grade, grade_tbl, ttg, ttg_tbl, commit, commit_tbl
                        )
                    );
                }
                catch (e : Exception)
                {

                }
            }
            return fpl;
        }
    }
}
data class focus_progress_exam(
    val exam_name : String,
    val exam_year : String,
    val grade : String,
    val grade_tbl : String,
    val ttg : String,
    val ttg_tbl : String,
    val commit : String,
    val commit_tbl : String,
) {
    fun get(s : String) : String
    {
        return when(s) {
            "exam_name" -> exam_name;
            "exam_year" -> exam_year;
            "grade" -> grade;
            "ttg" -> ttg;
            "commit" -> commit;
            "grade_tbl" -> grade_tbl;
            "ttg_tbl" -> ttg_tbl;
            "commit_tbl" -> commit_tbl;
            else -> "";
        }
    }
};
class focus_credential(val ctx : MutableContextWrapper, val app : Application) : AndroidViewModel(app)
{
    val crm : CredentialManager = CredentialManager.create(ctx);
    /** Asks the default password manager to save the login. done(true) only if it was saved. */
    fun register_password(username : String, password : String, done : ((Boolean) -> Unit)? = null) = viewModelScope.launch {
        val pass_request = CreatePasswordRequest(id = username, password = password);
        coroutineScope {
            try {
                crm.createCredential(ctx, pass_request)
                done?.invoke(true);
            } catch (e: CreateCredentialException) {
                Log.e("cred", "Password manager did not save the login", e);
                done?.invoke(false);
            }
        }
    }
    fun get_accounts(fn : (Credential?) -> Unit) = viewModelScope.launch {
        val po = GetPasswordOption();
        val c_req = GetCredentialRequest.Builder().addCredentialOption(po).build()
        coroutineScope {
            try
            {
                val res = crm.getCredential(ctx, c_req);
                fn(res.credential);
            }
            catch(e : Exception)
            {
                Log.println(Log.DEBUG, "eg", "${e.printStackTrace()}");
                fn(null);
            }
        }
    }
}
class deck_list_adapter(ctx : Context, c : Cursor, val items : ArrayList<flashcard_deck>) : CursorAdapter(ctx, c, false)
{
    var text_view : TextView? = null;

    override fun bindView(
        p0: View,
        p1: Context,
        p2: Cursor
    ) {
        text_view?.text = items[p2.position].deck_name;
    }

    override fun newView(
        p0: Context,
        p1: Cursor,
        p2: ViewGroup
    ): View? {
        val layout = LayoutInflater.from(p0);
        val view = layout.inflate(R.layout.search_suggestions, p2, false);
        text_view = view.findViewById<TextView>(R.id.search_text);
        return text_view;
    }

}
class bullet_span_better(
    val bullet_radius: Float = 4f,
    val gap_width: Float = 2f,
    val height : Float = 5f,
    val end : Int,
    val bullet_text : String = "",
) : LeadingMarginSpan, LineHeightSpan
{
    override fun drawLeadingMargin(
        canvas: Canvas,
        paint: Paint,
        x: Int,
        dir: Int,
        top: Int,
        baseline: Int,
        bottom: Int,
        text: CharSequence,
        start: Int,
        end: Int,
        first: Boolean,
        layout: Layout?
    ) {
        val spanned = text as Spanned;
        if(spanned.getSpanStart(this) != start)
            return;

        val old = paint.textSize;
        if(bullet_text.isNotEmpty())
            paint.textSize = bullet_radius;

        val bounds = Rect();
        val height = if(bullet_text.isEmpty()) bullet_radius*2f else
        {
            paint.getTextBounds(bullet_text, 0, bullet_text.length, bounds);
            -(bounds.height().toFloat()/2f);
        };

        val y_pos : Float;
        if(layout != null)
            y_pos = layout.getLineBaseline(layout.getLineForOffset(start)).toFloat() - height;
        else
            y_pos = (top + bottom)/2f;

        if(bullet_text.isEmpty()) {
            val x_pos = x + dir * bullet_radius;
            canvas.drawCircle(x_pos, y_pos, bullet_radius, paint);
        }
        else
        {
            val x_pos = x+dir * (bounds.width()/2f);
            canvas.drawText(bullet_text, x_pos-bounds.width()/2f, y_pos-bounds.height()/2f, paint);
        }
        if(bullet_text.isNotEmpty())
            paint.textSize = old;
    }

    override fun getLeadingMargin(p0: Boolean): Int {
        if(bullet_text.isNotEmpty())
            return (bullet_radius + gap_width).roundToInt();
        return (2 * bullet_radius + gap_width).roundToInt();
    }

    override fun chooseHeight(
        p0: CharSequence?,
        p1: Int,
        p2: Int,
        p3: Int,
        p4: Int,
        p5: Paint.FontMetricsInt
    ) {
        if(p2 < end)
            return;
        //p5.ascent += (height/2f).roundToInt();
        p5.descent += (height/2f).roundToInt();
    }
}
class maths_typeface_span : MetricAffectingSpan
{
    val typeface : Typeface;

    constructor(typeface : Typeface) {
        this.typeface = typeface;
    }

    override fun updateDrawState(ds: TextPaint) {
        ds.typeface = typeface;
    }

    override fun updateMeasureState(ds: TextPaint) {
        ds.typeface = typeface;
    }
}
fun get_spanned_filtered(text : Spanned, start : Int, end : Int, rem : Any) : Spanned
{
    val spans = text.getSpans(start, end, Any::class.java);
    val spanb = spans.filter { it != rem };

    val ntext = text.substring(start, end);
    val spanstr = SpannableString(ntext);
    spanb.forEach {
        val st = text.getSpanStart(it) - (start);
        val et = text.getSpanEnd(it) - (start);

        Log.println(Log.DEBUG, "iti", "${it.javaClass}");

        spanstr.setSpan(it, st.coerceAtLeast(0), et.coerceAtMost(ntext.length), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
    }
    return spanstr;
}
class maths_script_span(val superscript : Boolean, val scale : Float, val shift : Float, val pad : Float) : ReplacementSpan()
{
    var separate : Int = 0;
    var ending : Int = 0;
    fun set_separate(sep : Int)
    {
        separate = sep;
    }
    fun set_ending(end : Int)
    {
        ending = end;
    }
    override fun draw(
        canvas: Canvas,
        text: CharSequence,
        start: Int,
        end2: Int,
        x: Float,
        top: Int,
        y: Int,
        bottom: Int,
        paint: Paint
    ) {
        if(text !is Spanned)
            return;
        //Log.println(Log.DEBUG, "trying", "${start} .. ${end}");
        if(text.getSpanStart(this) != start) return;
        val tp = TextPaint(paint);
        val tp_b = TextPaint(paint);
        Log.println(Log.DEBUG, "tps", "${tp.textSize}");
        tp.textSize *= scale;
        Log.println(Log.DEBUG, "tps", "${tp.textSize}");

        val decr = if(!superscript) tp.textSize;
        else -tp.textSize;

        val spanstr = get_spanned_filtered(text, start, start+ending, this);

        val w_b = Layout.getDesiredWidth(spanstr, 0, separate, tp_b).roundToInt().coerceAtLeast(1);
        val w = Layout.getDesiredWidth(spanstr, separate, spanstr.length, tp).roundToInt().coerceAtLeast(1);

        val slb = StaticLayout.Builder.obtain(spanstr, separate, spanstr.length, tp, w);
        val sl = slb.build();

        val slb_b = StaticLayout.Builder.obtain(spanstr, 0, separate, tp_b, w_b);
        val sl_b = slb_b.build();

        //val drawTop = (y + shift * decr) - sl.getLineBaseline(0);
        canvas.withTranslation(x, y.toFloat() - sl_b.getLineBaseline(0)) {
            sl_b.draw(this)
        }
        val off = if(!superscript) sl_b.getLineDescent(0);
        else sl_b.getLineAscent(0);
        val asc = if(!superscript) -sl.getLineAscent(0);
        else sl.getLineAscent(0);
        canvas.withTranslation(x+pad+w_b, y+off+asc*(1f-shift)) {
            sl.draw(this);
        }

        //if(spanstr.length > 2)
        //    Log.println(Log.DEBUG, "rendering", "${spanstr.substring(0, separate)} ^ ${spanstr.substring(separate, spanstr.length)} full ${spanstr.toString()} .. ${start} .. ${end}");
    }

    override fun getSize(
        paint: Paint,
        text: CharSequence,
        start: Int,
        end2: Int,
        fm: Paint.FontMetricsInt?
    ): Int {
        if(text !is Spanned)
            return 0;
        if(text.getSpanStart(this) != start) return 0;

        val tp = TextPaint(paint);
        val tp_b = TextPaint(paint);
        tp.textSize *= scale;

        val spanstr = get_spanned_filtered(text, start, start+ending, this);

        val w = Layout.getDesiredWidth(spanstr, separate, spanstr.length, tp).roundToInt().coerceAtLeast(1);
        val slb = StaticLayout.Builder.obtain(spanstr, separate, spanstr.length, tp, w);
        val sl = slb.build();

        val w_b = Layout.getDesiredWidth(spanstr, 0, separate, tp_b).roundToInt().coerceAtLeast(1);
        val slb_b = StaticLayout.Builder.obtain(spanstr, 0, separate, tp_b, w_b);
        val sl_b = slb_b.build();


        if(fm == null)
            return w + pad.roundToInt() + w_b;

        val decr = if(!superscript) tp.textSize;
        else -tp.textSize;
        //if(fm == null)
        //    return w;
        val bfm = paint.fontMetricsInt;

        val asc = if(!superscript) -sl_b.getLineAscent(0);
        else sl_b.getLineAscent(0);

        val above_base = -sl.getLineBaseline(0) + (asc*(1f-shift)).roundToInt();
        val below_base = (sl.height - sl.getLineBaseline(0)) + (asc*(1f-shift)).roundToInt();

        Log.println(Log.DEBUG, "FUCVOAFGKDJ", "${fm.ascent} ${fm.bottom} ${sl_b.getLineAscent(0)} ${sl_b.getLineBottom(0)} ${
            sl_b.getLineDescent(
                0
            )
        }");

        val asc_add = if(superscript) ((1f-shift)*sl.getLineAscent(0)).roundToInt() else 0;
        val desc_add = if(superscript) -((1f-shift)*sl.getLineAscent(0)).roundToInt() else 0;

        fm.ascent = sl_b.getLineAscent(0) + asc_add;
        fm.top = sl_b.getLineAscent(0) + sl_b.topPadding + asc_add;

        fm.descent = sl_b.getLineDescent(0) + desc_add;
        fm.bottom = sl_b.getLineDescent(0) + sl_b.bottomPadding + desc_add;

        Log.println(Log.DEBUG, "h-a: ", "${sl_b.height} .. ${-fm.ascent + fm.descent} ${tp.textSize}");

        Log.println(Log.DEBUG, "text", "tbf ${sl.text} taf ${sl_b.text} ... ${spanstr.toString()}");
        //fm.ascent = minOf(bfm.ascent, above_base)
        //fm.top = minOf(bfm.top, above_base)
        //fm.descent = minOf(bfm.descent, below_base)
        //fm.bottom = minOf(bfm.bottom, below_base)

        return w + pad.roundToInt() + w_b;
    }

}
enum class matrix_col_separator
{
    MATRIX_SQUARE,
    FRACTION_DIVIDE,
    MATRIX_DET,
}
class matrix_col_span(val ncols : Int, val pad : Float, val separator : matrix_col_separator, val bar_width : Float) : ReplacementSpan()
{
    val divisors = ArrayList<Pair<Int, Int>>();
    var width_me = 0;
    var row_heights : Array<Float> = emptyArray();
    var entry_dimens : Array<Pair<Int, Int>> = emptyArray();
    fun add_col_range(ds : Int, de : Int)
    {
        divisors.add(Pair(ds, de));
    }

    override fun draw(
        canvas: Canvas,
        text: CharSequence,
        start: Int,
        end: Int,
        x: Float,
        top: Int,
        y: Int,
        bottom: Int,
        paint: Paint
    ) {
        if(text !is Spanned)
            return;
        if(text.getSpanStart(this) != start)
            return;
        var i = 0;
        var scale = 1.0f;
        text.getSpans(start, end, Any::class.java).forEach {
            val st = text.getSpanStart(it);
            val et = text.getSpanEnd(it);
            if(st > start || et < end || (it.javaClass !in listOf<Any>(matrix_col_span::class.java,
                    maths_script_span::class.java)) || it == this)
                return@forEach;
            if(it.javaClass == maths_script_span::class.java)
                scale *= (it as maths_script_span).scale;
            else if((it as matrix_col_span).separator == matrix_col_separator.FRACTION_DIVIDE)
                scale *= 0.7f;
        };
        scale *= scale;

        //canvas.drawRect(x, top-1f, x+100f, top+1f, paint);

        val top = (y - row_heights[row_heights.size-1]/2f).roundToInt();

        //canvas.drawRect(x, top-1f, x+100f, top+1f, paint);
        //canvas.drawRect(x, bottom-1f, x+100f, bottom+1f, paint);

        val tf = paint.typeface;
        paint.typeface = Typeface.SERIF;
        val txp = TextPaint().apply {
            if (paint is TextPaint) set(paint) else set(paint)
        }
        if(separator == matrix_col_separator.FRACTION_DIVIDE) {
            scale *= 0.7f;
            txp.textSize *= 0.7f;
        }
        val bracket_bounds = Rect();
        val mxht = row_heights.last();
        if(separator == matrix_col_separator.MATRIX_SQUARE) {
            paint.getTextBounds("[", 0, 1, bracket_bounds)
            val mxr = (divisors.size) / ncols;

            canvas.withScale(
                1.0f,
                mxht / bracket_bounds.height(),
                pivotX = x,
                pivotY = top.toFloat()
            ) {
                canvas.drawText("[", x, top.toFloat() - bracket_bounds.top, paint);
            }
        }
        else if(separator == matrix_col_separator.MATRIX_DET)
            canvas.drawRect(x, top.toFloat(), x+bar_width*scale, top+mxht, paint);

        val pado2 = if(separator == matrix_col_separator.MATRIX_SQUARE || separator == matrix_col_separator.MATRIX_DET) pad*scale/2f else 0f;
        val topA = divisors.size / ncols - 1;
        var th = 0;
        for(div in divisors)
        {
            val row = i % (divisors.size / ncols);
            val col = i / (divisors.size / ncols);
            val spans = text.getSpans(div.first+start, div.second+start, Any::class.java);
            val spanb = spans.filter { it != this };

            val ntext = text.substring(div.first+start, div.second+start);
            val spanstr = SpannableString(ntext);
            spanb.forEach {
                val st = text.getSpanStart(it) - (div.first+start);
                val et = text.getSpanEnd(it) - (div.first+start);

                Log.println(Log.DEBUG, "iti", "${it.javaClass}");

                spanstr.setSpan(it, st.coerceAtLeast(0), et.coerceAtMost(ntext.length), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
            }

            Log.println(Log.DEBUG, "tt", "$spanstr");

            val slb = StaticLayout.Builder.obtain(spanstr, 0, ntext.length, txp, width_me);
            val sl = slb.setAlignment(Alignment.ALIGN_CENTER).build();

            val dimen = entry_dimens[i];
            val hg = row_heights[row];
            val hgh = if(row == topA) row_heights[row+1];
            else row_heights[row+1]-pad*scale;

            Log.println(Log.DEBUG, "ooo3", "${hgh} - ${hg} row ${row} ${dimen.first}");

            val mid = ((hgh-hg) - dimen.first)/2f;
            //val sl = StaticLayout(text, pd+start, div+start, txp, canvas.width, Alignment.ALIGN_CENTER, 1.0f, 0.0f, false);
            //canvas.drawText(text, pd+start, div+start, x, top - i * paint.fontMetrics.ascent, paint);
            canvas.withTranslation(x+width_me*col+pad*scale*col+bracket_bounds.width()+pado2, (top+hg+mid)) {
                sl.draw(this);
            };
            i++;
        }

        if(separator == matrix_col_separator.FRACTION_DIVIDE)
        {
            for(i in 0 until topA) {
                val hgh = row_heights[i+1]-pad*scale;
                val sep = top + hgh + (pad*scale - bar_width*scale) / 2f;
                canvas.drawRect(x, sep, x + width_me * ncols + pad*scale * (ncols - 1), sep+bar_width*scale + bar_width*scale, paint);
                //canvas.drawRect(x, top+row_heights[i]-0.5f, x + width_me * ncols + pad*scale * (ncols - 1), top+row_heights[i]+0.5f + bar_width*scale, paint);
                //canvas.drawRect(x, top+row_heights[i+1]-0.5f-pad*scale, x + width_me * ncols + pad*scale * (ncols - 1), top+row_heights[i+1]-pad*scale+0.5f + bar_width*scale, paint);
                //canvas.drawRect(x, top+row_heights[i+2]-0.5f, x + width_me * ncols + pad*scale * (ncols - 1), top+row_heights[i+2]+0.5f + bar_width*scale, paint);
            }
        }

        if(separator == matrix_col_separator.MATRIX_SQUARE) {
            canvas.withScale(
                1.0f,
                mxht / bracket_bounds.height(),
                pivotX = x + width_me * ncols + pad*scale * (ncols - 1) + bracket_bounds.width() + pad*scale,
                pivotY = top.toFloat()
            ) {
                canvas.drawText(
                    "]",
                    x + width_me * ncols + pad*scale * (ncols - 1) + bracket_bounds.width() + pad*scale,
                    top.toFloat() - bracket_bounds.top,
                    paint
                );
            }
        }
        else if(separator == matrix_col_separator.MATRIX_DET)
            canvas.drawRect(x + width_me * ncols + pad*scale * (ncols - 1) + bar_width*scale + pad*scale, top.toFloat(), x + width_me * ncols + pad*scale * (ncols - 1) + pad*scale+bar_width*scale*2f, top+mxht, paint);

        paint.typeface = tf;
    }

    override fun getSize(
        paint: Paint,
        text: CharSequence,
        start: Int,
        end: Int,
        fm: Paint.FontMetricsInt?
    ): Int {
        if(text !is Spanned)
            return 0;
        if(text.getSpanStart(this) != start)
            return 0;
        var mxw = 0;

        var scale = 1.0f;
        text.getSpans(start, end, Any::class.java).forEach {
            val st = text.getSpanStart(it);
            val et = text.getSpanEnd(it);
            if(st > start || et < end || (it.javaClass !in listOf<Any>(matrix_col_span::class.java,
                    maths_script_span::class.java)) || it == this)
                return@forEach;
            if(it.javaClass == maths_script_span::class.java)
                scale *= (it as maths_script_span).scale;
            else if((it as matrix_col_span).separator == matrix_col_separator.FRACTION_DIVIDE)
                scale *= 0.7f;
        };
        //var mxh = 0;
        var ss = 0;
        val txp = TextPaint().apply {
            if (paint is TextPaint) set(paint) else set(paint)
        }
        if(separator == matrix_col_separator.FRACTION_DIVIDE)
            scale *= 0.7f;

        txp.textSize *= scale;

        var rows_hiehgt = Array<Float>(divisors.size/ncols + 1, {0f});
        var entry_hiehgts = Array<Pair<Int, Int>>(divisors.size, {Pair(0,0)});

        for(i in divisors.indices) {
            val div = divisors[i];
            val bounds = Rect();

            val spans = text.getSpans(div.first+start, div.second+start, Any::class.java);
            val spanb = spans.filter { it != this };

            Log.println(Log.DEBUG, "ll", "end-start $end-$start = ${end-start}");
            val ntext = text.substring(div.first+start, div.second+start);
            val spanstr = SpannableString(ntext);
            spanb.forEach {
                val st = text.getSpanStart(it) - (div.first+start);
                val et = text.getSpanEnd(it) - (div.first+start);

                Log.println(Log.DEBUG, "iti", "${it.javaClass}");

                spanstr.setSpan(it, st.coerceAtLeast(0), et.coerceAtMost(ntext.length), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
            }

            val bound = Rect();
            txp.getTextBounds(spanstr.toString(), 0, ntext.length, bound);
            Log.println(Log.DEBUG, "hmm", "${bound.height()} ${txp.ascent() - txp.descent()}");
            val slb = StaticLayout.Builder.obtain(spanstr, 0, ntext.length, txp, 4000);
            val sl = slb.setAlignment(Alignment.ALIGN_CENTER).build();
            //spanstr.getSpans(0, spanstr.length, Any::class.java).forEach {
            //    Log.println(Log.DEBUG, "iti2", "${it.javaClass}");
            //}
            Log.println(Log.DEBUG, "tps", "${txp.textSize}");
            val wid = Layout.getDesiredWidth(spanstr, txp);
            Log.println(Log.DEBUG, "mxm42", "${sl.height} of ${spanstr.toString()}");
            //paint.getTextBounds(text.toString(), div.first+start, div.second+start, bounds);
            val row = i % (divisors.size / ncols);
            if(wid > mxw)
                mxw = wid.roundToInt();
            if(sl.height > rows_hiehgt[row])
                rows_hiehgt[row] = sl.height.toFloat();
            entry_hiehgts[i] = sl.height to sl.width;
            //ss = div;
        }
        var bar_addend = (if(separator == matrix_col_separator.FRACTION_DIVIDE) bar_width*scale else 0f);
        var total_height = 0f;
        for(i in 0 until rows_hiehgt.size-1) {
            val mxh = rows_hiehgt[i];
            Log.println(Log.DEBUG, "hg", "${mxh}");
            rows_hiehgt[i] = total_height;
            total_height += mxh + pad*scale + bar_addend;
        }
        rows_hiehgt[rows_hiehgt.size-1] = total_height - pad*scale - bar_addend;
        total_height -= pad*scale + bar_addend;
        row_heights = rows_hiehgt;
        entry_dimens = entry_hiehgts;
        val bracket_bounds = Rect();
        if(separator == matrix_col_separator.MATRIX_SQUARE)
            paint.getTextBounds("(", 0, 1, bracket_bounds);
        else if(separator == matrix_col_separator.MATRIX_DET)
            bracket_bounds.right = (bar_width*scale).roundToInt();
        //height_single = mxh;
        val pd_add = if(separator == matrix_col_separator.MATRIX_SQUARE || separator == matrix_col_separator.MATRIX_DET) pad*scale else 0f;
        width_me = mxw;
        val cols = divisors.size;
        if(fm == null)
            return width_me* ncols + (pad*scale*(ncols-1)+pd_add).roundToInt() + bracket_bounds.width()*2;

        Log.println(Log.DEBUG, "mm", "${Log.getStackTraceString(Throwable())}");
        Log.println(Log.DEBUG, "totalhgg", "${total_height}");
        fm.ascent = (-total_height/2f).roundToInt();
        fm.top = (-total_height/2f).roundToInt();
        fm.descent = (total_height/2f).roundToInt();
        fm.bottom = (total_height/2f).roundToInt();
        return width_me* ncols + (pad*scale*(ncols-1)+pd_add).roundToInt() + bracket_bounds.width()*2;
    }

}
class barstyle_span(val centre : Boolean, val bar_height : Float) : LineBackgroundSpan, LineHeightSpan
{
    override fun drawBackground(
        canvas: Canvas,
        paint: Paint,
        left: Int,
        right: Int,
        top: Int,
        baseline: Int,
        bottom: Int,
        text: CharSequence,
        start: Int,
        end: Int,
        lineNumber: Int
    ) {
        if(text !is Spanned)
            return;

        val start_span = text.getSpanStart(this);
        val end_span = text.getSpanEnd(this);

        val drw_s = start_span.coerceAtLeast(start);
        val drw_e = end_span.coerceAtMost(end);
        if(drw_s >= drw_e)
            return;
        val spans = text.getSpans(drw_s, drw_e, barstyle_span::class.java);
        val idx = spans.size - spans.indexOf(this).coerceAtLeast(0) - 1;

        val sx : Float;
        val ex : Float;

        Log.println(Log.DEBUG, "tA", "${paint.textAlign}");

        if(centre)
        {
            val wd = Layout.getDesiredWidth(text, start, end, TextPaint(paint));
            val lft = ((left + right) - wd)/2f;
            sx = lft + Layout.getDesiredWidth(text, start, drw_s, TextPaint(paint));
            ex = sx + Layout.getDesiredWidth(text, drw_s, drw_e, TextPaint(paint));
        }
        else {
            sx = left + Layout.getDesiredWidth(text, start, drw_s, TextPaint(paint));
            ex = sx + Layout.getDesiredWidth(text, drw_s, drw_e, TextPaint(paint));
        }

        val bar_top = baseline + paint.fontMetrics.ascent
        val stack_off = idx * (bar_height*3);

        val drw_top = bar_top - stack_off;
        canvas.drawRect(sx, drw_top, ex, drw_top - bar_height, paint);
    }

    override fun chooseHeight(
        text: CharSequence,
        start: Int,
        end: Int,
        spanstartv: Int,
        lineHeight: Int,
        fm: Paint.FontMetricsInt
    ) {
        if(text !is Spanned)
            return;
        val spans = text.getSpans(start, end, barstyle_span::class.java);
        if(spans.firstOrNull() != this)
            return;

        var max_depth = 0;
        for(i in start until end)
        {
            val spans_cur = text.getSpans(i, i+1, barstyle_span::class.java);
            if(spans_cur.size > max_depth)
                max_depth = spans_cur.size;
        }

        if(max_depth > 0)
        {
            var sz = (max_depth * 3) * bar_height + bar_height*10;
            fm.ascent -= sz.roundToInt();
            fm.top -= sz.roundToInt();
        }
    }
}
//var timetable_widget_data : ArrayList<timetable_day> = ArrayList<timetable_day>(6);
var hce_supported = false;
class focus_main : AppCompatActivity() {
    var date: GregorianCalendar = create_gregorian();
    var sdfmt4: SimpleDateFormat = SimpleDateFormat("EEEE, d'th' MMMM yyyy");
    var sdfmt3: SimpleDateFormat = SimpleDateFormat("EEEE, d'rd' MMMM yyyy");
    var sdfmt2: SimpleDateFormat = SimpleDateFormat("EEEE, d'nd' MMMM yyyy");
    var sdfmt1: SimpleDateFormat = SimpleDateFormat("EEEE, d'st' MMMM yyyy");
    var json_sdf: SimpleDateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    var fc_sdf = SimpleDateFormat("dd/MM/yy");
    var week_starts = arrayOfNulls<GregorianCalendar>(2);
    var days = arrayOfNulls<timetable_day>(12);
    //var views = arrayOfNulls<timetable_view>(4);
    var lbody: String? = null;
    var lbody_2 : String? = null;
    var progresses = ArrayList<focus_progress_lesson>();
    var intermd_data = ArrayList<Pair<String, String>>();
    var web_view: WebView? = null;
    var person_name: String? = null;
    var self_person: Boolean = false;
    var nulltimetable_day: timetable_day? = null;
    var cache_view: week_view? = null;
    var friends = ArrayList<timetable_friend>();
    var cur_selced = -1;
    var unloaded: AtomicBoolean = AtomicBoolean(true);
    var flash_sem = Semaphore(-1);
    var current_lesson = 0;

    // bus_stopped : AtomicBoolean = AtomicBoolean(false);
    var shared_prefs: SharedPreferences? = null;
    var widget_prefs : SharedPreferences? = null;
    var hide_friends: Boolean = false;
    //var nmod_count : AtomicInt = AtomicInt(0);
    val alive_sem = Semaphore(-1);
    var nfc_adapter: NfcAdapter? = null;
    val share_version = 4;
    val progress_version = 1;
    var try_login = false;
    var timetable_expect : AtomicInt = AtomicInt(-1);
    var export_deck_lambda : (() -> flashcard_deck)? = null;
    // bundled QR scanner, used when Google Play services is missing
    val scan_qr = registerForActivityResult(ScanContract()) {
        it.contents?.let { text -> load_friend_week_data(text) };
    }
    val export_flashcards = registerForActivityResult(ActivityResultContracts.CreateDocument("application/xml"), {
        Log.println(Log.DEBUG, "result", "$it");
        if(it == null) return@registerForActivityResult;
        Log.println(Log.DEBUG, "it", it.toString());

        val deck = export_deck_lambda?.invoke() ?: return@registerForActivityResult;

        val xml = flashcard_deck_xml.serialise_deck(deck);
        try {
            contentResolver.openOutputStream(it, "wt")?.use { out -> out.write(xml.toByteArray(Charsets.UTF_8)) }
        } catch(e : Exception) {
            Log.e("deck", "Unable to export deck", e);
            Toast.makeText(this, "Couldn't save the deck file.", Toast.LENGTH_LONG).show();
        }
    })
    var add_deck_lambda : ((flashcard_deck) -> Unit)? = null;
    val import_flashcards = registerForActivityResult(ActivityResultContracts.OpenDocument()) {
        Log.println(Log.DEBUG, "result", "$it");
        if(it == null) return@registerForActivityResult;

        Log.println(Log.DEBUG, "it", it.toString());

        val data = try {
            contentResolver.openInputStream(it)?.use { stream -> stream.read_text_limited(25_000_000) }
                ?: throw IllegalStateException("Unable to open deck")
        } catch(e : Exception) {
            Log.e("deck", "Unable to read deck", e);
            Toast.makeText(this, "Couldn't open that deck file.", Toast.LENGTH_LONG).show();
            return@registerForActivityResult;
        }

        val res = try {
            val parsed = flashcard_deck_xml.parse_flashcard_deck(data);
            if(parsed.deck_name.isBlank()) deck_with_name(parsed, "Imported deck") else parsed;
        } catch(e : Exception) {
            Log.e("deck", "Not a FocusFinder deck", e);
            Toast.makeText(this, "That file isn't a FocusFinder flashcard deck.", Toast.LENGTH_LONG).show();
            return@registerForActivityResult;
        }

        add_deck_lambda?.invoke(res);
    };

    //var pending_intent : PendingIntent? = null;
    //var share_act = share();
    //var nfc_adapter : NfcAdapter? = null;
    val nfc_reader = focus_nfc_reader(this);
    lateinit var fcrm : focus_credential;
    val flash_observer : Observer<List<flashcard_deck>> = Observer { decks ->
        if(!flash_sem.tryAcquire())
            return@Observer;

        flashcards_loaded(decks);
    }
    val cache_observer: Observer<List<week_cached>> = Observer<List<week_cached>> { week_caches ->

        val v = timetable_expect.get();
        if(v >= 0 && week_caches.size != v)
            return@Observer;
        timetable_expect.set(-1);
        if (unloaded.getAndSet(false)) {
            friends.clear();

            val calendar = Calendar.getInstance(Locale.getDefault())
            val firstDayInt = calendar.getFirstDayOfWeek()

            var gcur = create_gregorian();
            var week_id = gcur.get(Calendar.WEEK_OF_YEAR);
            if (gcur.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY && firstDayInt == Calendar.SUNDAY)
                week_id--;

            var week_day = gcur.get(Calendar.DAY_OF_YEAR);
            var hour_m = gcur.get(Calendar.HOUR_OF_DAY);
            var minu = gcur.get(Calendar.MINUTE);

            //if (hour_m < 8 || (hour_m == 8 && minu <= 45))
            //    week_day--;

            var tc: week_cached? = null;
            var t = false;

            // Friend timetables are recurring templates, not week-specific
            // cache entries. Always restore every friend regardless of the
            // week_id embedded when the share was originally imported.
            // Only the user's own timetable remains tied to the current week.
            for (cachedWeek in week_caches) {
                if (!cachedWeek.is_main) {
                    load_cache(cachedWeek, false);
                } else if (cachedWeek.week_id == week_id) {
                    if (load_cache(cachedWeek, true)) {
                        tc = cachedWeek;
                        t = true;
                    }
                }
            }
            if (!t)
                load_webview();
            else if (tc != null) {
                init_login();
                val week = tc;
                self_person = true;
                person_name = week.name;
                cur_selced = -1;

                progresses.clear();
                progresses.addAll(week.progress_lessons);

                for(i in 0 until 2)
                {
                    val s = week.week_starts[i];
                    val zdt = ZonedDateTime.parse(s, DateTimeFormatter.ISO_DATE_TIME);
                    val gc = create_gregorian();
                    gc.timeInMillis = GregorianCalendar.from(zdt).timeInMillis;
                    week_starts[i] = gc;
                }

                val udate = date;
                date = create_gregorian();
                date.timeInMillis = week_starts[0]!!.timeInMillis;
                date.set(Calendar.DAY_OF_WEEK, udate.get(Calendar.DAY_OF_WEEK));

                for (i in 0 until 12) {
                    val wid = i/6
                    days[i] = timetable_day(nulltimetable_day!!, i, week_starts[wid]!!);
                }
                val len = min(week.week_days.day_list.size, 12);
                for (i in 0 until len) {
                    val wid = i/6
                    val week = week.week_days.day_list[i];

                    Log.println(Log.DEBUG, "dbgp", "${week.week_day_data} ${week.week_day}")

                    days[week.week_day]?.interpret(week.week_day_data);
                    val di = create_gregorian();
                    di.timeInMillis = week_starts[wid]!!.timeInMillis;
                    di.set(Calendar.DAY_OF_WEEK, (i%6) + Calendar.MONDAY);
                    days[week.week_day]?.set_day_id(di);
                }
                update_widgets();

                //timetable_widget_data.clear();
                //timetable_widget_data.addAll(days.filterNotNull());

                ui_timetable();
                ui_timetable_exits();
            }
        }
    }

    fun update_widgets() {

        widget_prefs?.edit {
            val bos = ByteArrayOutputStream();
            val os = ObjectOutputStream(bos)
            os.writeObject(days.toList());
            os.close()

            val ar = bos.toByteArray();
            bos.close();

            val gs = Gson().toJson(ar);
            putString("widget_cache", gs);
        }

        val aman = AppWidgetManager.getInstance(this);
        val ids: IntArray =
            aman.getAppWidgetIds(ComponentName(this, timetable_widget::class.java)) ?: return;

        val intent = Intent()
        intent.action = timetable_widget_update
        intent.setClass(this, timetable_widget::class.java);
        intent.putExtra(timetable_widget_ids, ids);
        sendBroadcast(intent);
    }

    fun disable_nfc(a: Boolean) {
        if (!hce_supported)
            return;

        CardEmulation.getInstance(nfc_adapter)?.unsetPreferredService(this);

        val component = ComponentName(this, focus_nfc_service::class.java)
        this.packageManager.setComponentEnabledSetting(
            component,
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP
        )
        if (a) {
            nfc_adapter?.enableReaderMode(
                this,
                nfc_reader,
                NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_NFC_B,
                null
            );
        }
    }

    fun enable_nfc() {
        if (!hce_supported)
            return;

        nfc_adapter?.disableReaderMode(this);

        val component = ComponentName(this, focus_nfc_service::class.java)
        this.packageManager.setComponentEnabledSetting(
            component,
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )

        CardEmulation.getInstance(nfc_adapter)?.setPreferredService(
            this,
            ComponentName(this, focus_nfc_service::class.java)
        );
    }

    fun week_id_of(greg : GregorianCalendar) : Int
    {
        var wk = 0;
        for(i in 0 until 2)
        {
            if(greg.get(Calendar.WEEK_OF_YEAR) == week_starts[i]?.get(Calendar.WEEK_OF_YEAR))
            {
                wk = i;
                break;
            }
        }
        return wk;
    }
    fun current_week_id() : Int
    {
        return week_id_of(date);
    }
    fun get_nfree_same(doi : Int, i : Int, ev : timetable_event?) : ArrayList<String>
    {
        val s = ArrayList<String>();
        for(j in 0 until friends.size)
        {
            if(hide_friends || ev == null)
                break;
            if(friends[j].person_name == person_name && !self_person)
                continue;
            var gc1: GregorianCalendar = create_gregorian();
            gc1.timeInMillis = friends[j].week_starts[0]!!.timeInMillis;
            gc1.set(Calendar.DAY_OF_WEEK, date.get(Calendar.DAY_OF_WEEK));

            var gc2: GregorianCalendar = create_gregorian();
            gc2.timeInMillis = friends[j].week_starts[1]!!.timeInMillis;
            gc2.set(Calendar.DAY_OF_WEEK, date.get(Calendar.DAY_OF_WEEK));

            var dt: GregorianCalendar = create_gregorian();
            dt.timeInMillis = (date.timeInMillis / 1000 / 60 / 60 / 24) * 24 * 60 * 60 * 1000;

            if (gc1.timeInMillis != dt.timeInMillis && gc2.timeInMillis != dt.timeInMillis)
                continue;

            var dy: timetable_day? = friends[j].days[doi];
            if(dy?.events[i]?.title == ev.title &&
                dy.events[i]?.room == ev.room &&
                dy.events[i]?.staff == ev.staff &&
                dy.events[i]?.time_start?.get(Calendar.HOUR_OF_DAY) == ev.time_start.get(Calendar.HOUR_OF_DAY) &&
                dy.events[i]?.time_start?.get(Calendar.MINUTE) == ev.time_start.get(Calendar.MINUTE) &&
                dy.events[i]?.time_end?.get(Calendar.HOUR_OF_DAY) == ev.time_end.get(Calendar.HOUR_OF_DAY) &&
                dy.events[i]?.time_end?.get(Calendar.MINUTE) == ev.time_end.get(Calendar.MINUTE))
                s += friends[j].person_name;
        }
        return s;
    }
    fun get_free_shares(doi : Int, i : Int, ev : timetable_event?) : ArrayList<String>
    {
        val s = ArrayList<String>();
        for (j in 0 until friends.size) {
            if (hide_friends || ev == null)
                break;
            if(friends[j].person_name == person_name && !self_person)
                continue;
            var gc1: GregorianCalendar = create_gregorian();
            gc1.timeInMillis = friends[j].week_starts[0]!!.timeInMillis;
            gc1.set(Calendar.DAY_OF_WEEK, date.get(Calendar.DAY_OF_WEEK));

            var gc2: GregorianCalendar = create_gregorian();
            gc2.timeInMillis = friends[j].week_starts[1]!!.timeInMillis;
            gc2.set(Calendar.DAY_OF_WEEK, date.get(Calendar.DAY_OF_WEEK));

            var dt: GregorianCalendar = create_gregorian();
            dt.timeInMillis = (date.timeInMillis / 1000 / 60 / 60 / 24) * 24 * 60 * 60 * 1000;
            //Log.println(Log.DEBUG, "ttt", "${dt.timeInMillis} ?= ${gc.timeInMillis}");
            if (gc1.timeInMillis != dt.timeInMillis && gc2.timeInMillis != dt.timeInMillis)
                continue;
            var dy: timetable_day? = friends[j].days[doi];
            if (dy?.events[i]?.title == "Study Period" || dy?.events[i]?.title == "Personal Development")
                s += friends[j].person_name;
        }
        return s;
    }
    private fun update_timetable_action_bar_date() {
        val day = date.get(Calendar.DAY_OF_MONTH)
        val format = when (day % 10) {
            1 -> if (day in 11..13) sdfmt4 else sdfmt1
            2 -> if (day in 11..13) sdfmt4 else sdfmt2
            3 -> if (day in 11..13) sdfmt4 else sdfmt3
            else -> sdfmt4
        }
        val title = format.format(date.time)
        setTitle(title)
        supportActionBar?.setDisplayShowTitleEnabled(true)
    }
    fun update_texts() {
        update_timetable_action_bar_date();
        val wk = current_week_id();
        var d = date.get(Calendar.DAY_OF_WEEK) - 2;
        var day: timetable_day?;
        if (d < 0)
            day = nulltimetable_day;
        else
            day = days[d + wk*6];

        val scv = findViewById<RecyclerView>(R.id.rv_timetable);
        val adapt = scv.adapter as timetable_day_adapter;
        adapt.clear_day();

        for (i in 0 until 10) {
            val s: ArrayList<String> = ArrayList();
            //Log.println(Log.DEBUG, "dbg", "$i has ${views[vi]} with day ${day}");
            if(d >= 0)
            {
                if(day?.events[i]?.title == "Study Period" || day?.events[i]?.title == "Personal Development")
                    s += get_free_shares(d + wk*6, i, day.events[i]);
                else
                    s += get_nfree_same(d + wk*6, i, day?.events[i]);
            }
            if(day?.events[i] == null)
                continue
            adapt.set_day(
                timetable_day_adapter.timetable_view_event(
                    day.events[i]!!, s
                ), hide_friends
            );
        }
        adapt.notifyDataSetChanged();
    }

    fun bytearray_to_string(ba : ByteArray) :String
    {
        return ba.toString(Charsets.UTF_8);
        val s = StringBuilder(ba.size);
        for(b in ba) s.append(b.toInt().toChar());
        return s.toString();
    }
    fun decompress_94(event: String): String {
        /*var ascii_atlas = "!\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~";
        var sz = BigInteger("${ascii_atlas.length}");
        var bi = BigInteger("0");
        for(i in event.length-1 downTo 0 )
        {
            bi *= sz;
            bi += BigInteger("${ascii_atlas.indexOf(event[i])}");
        }
        var ba = bi.toByteArray();*/
        var ba = base94.decode(event);
        Log.println(Log.DEBUG, "ba: ", "${ba[0]}");

        var ifl = Inflater(true);
        ifl.setInput(ba);

        var bf = ByteArray(1024);
        var bos: ByteArrayOutputStream = ByteArrayOutputStream(event.length);
        while (!ifl.finished()) {
            val l = ifl.inflate(bf);
            bos.write(bf, 0, l);
        }
        val res = bos.toByteArray();
        bos.close();
        //Log.println(Log.DEBUG, "ba", "${ba.joinToString()} $bi");
        //var bis : ByteArrayInputStream = ByteArrayInputStream(ba);
        //var gz : GZIPInputStream = GZIPInputStream(bis);
        //var res = gz.readBytes();
        //gz.close();
        //bis.close();
        return bytearray_to_string(res);
        //return res.toString(Charsets.UTF_8)
    }
    fun string_to_bytearray(s : String) : ByteArray
    {
        return s.toByteArray(Charsets.UTF_8);
        val ba = ArrayList<Byte>();
        for(c in s) {
            assert(c.code < 0x100);
            ba.add(c.code.toByte())
        };
        return ba.toByteArray();
    }
    fun compress_94(event: String): String {

        var dfl = Deflater(Deflater.BEST_COMPRESSION, true);
        dfl.setInput(string_to_bytearray(event));
        dfl.finish();

        var bf = ByteArray(1024);
        var bos: ByteArrayOutputStream = ByteArrayOutputStream(event.length);
        while (!dfl.finished()) {
            val l = dfl.deflate(bf);
            bos.write(bf, 0, l);
        }
        //var gz : GZIPOutputStream = GZIPOutputStream(bos);
        //gz.write(event.toByteArray());
        //gz.close();
        var ba = bos.toByteArray();
        bos.close();

        return base94.encode(ba);


        /*var ascii_atlas = "!\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~";
        var output = StringBuilder();
        var bi : BigInteger = BigInteger(ba);
        //Log.println(Log.DEBUG, "ba2", "${ba.joinToString()} $bi");
        var sz = BigInteger("${ascii_atlas.length}");
        var zr = BigInteger("0");
        while(bi>zr)
        {
            var id = (bi % sz).intValueExact();
            output.append(ascii_atlas[id]);
            bi /= sz;
        }
        return output.toString();*/
    }

    override fun onResume() {
        super.onResume()
        Log.println(Log.DEBUG, "onresume", "$nfc_adapter");
        if (nfc_adapter == null)
            return;

        //val opts = Bundle();
        //opts.putInt(NfcAdapter.EXTRA_READER_PRESENCE_CHECK_DELAY, 250);
        //nfc_adapter?.enableForegroundDispatch(
        //    this,
        //    pending_intent,
        //    null,
        //    null //opts
        //);
        nfc_adapter?.enableReaderMode(
            this,
            nfc_reader,
            NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_NFC_B,
            null
        );
    }

    override fun onPause() {
        super.onPause();
        nfc_adapter?.disableReaderMode(this);

        disable_nfc(false);
    }

    fun do_share_activity() {
        set_ContentView(R.layout.activity_share)
        var weekd = nulltimetable_day;

        var final = StringBuilder();
        //Log.println(Log.DEBUG, "day_id", "is $dm bytes $bal");

        val sl = ArrayList<String>();
        for(i in 0 until 2) {
            val dm = week_starts[i]!!.timeInMillis / 1000 / 60 / 60 / 24;
            val bal = (64 - dm.countLeadingZeroBits() + 7) / 8;

            val bar = ByteArray(bal);
            for (i in 0 until bal) {
                val d = (dm shr (i * 8)) and 0xFF;
                bar[i] = d.toByte();
            }
            val s = base94.encode(bar, true);
            sl.add(s);
        }
        val v = (base94.timetable_atlas[share_version]).toString();
        final.append(v);
        final.append("^");
        final.append(sl.joinToString("~"));
        //final.append(date.timeInMillis/1000/60/60/24);
        final.append("^");
        final.append(person_name!!);
        final.append("^");

        val arrset = ArrayList<String>();
        val tstset = ArrayList<String>();
        val roms = ArrayList<String>();
        for (i in 0 until 12) {
            val day = days[i];
            if (day == null)
                continue;
            for (j in 0 until 10) {
                val ev = day.events[j];
                if (ev == null || ev.free)
                    continue;
                arrset.add(ev.title);
                if (ev.staff != "—")
                    tstset.add(ev.staff);
                if(ev.room != "—")
                    roms.add(ev.room);
            }
        }

        val set = arrset.toSet();
        val sar = set.toTypedArray();

        val tset = tstset.toSet();
        val tar = tset.toTypedArray();

        val rset = roms.toSet();
        val rar = rset.toTypedArray();

        for (i in 0 until set.size) {
            val s = sar[i];
            final.append(s);
            final.append("~");
        }
        final.append("^");

        for (i in 0 until tar.size) {
            val s = tar[i];
            final.append(s);
            final.append("~");
        }
        final.append("^");

        for (i in 0 until rar.size) {
            val s = rar[i];
            final.append(s);
            final.append("~");
        }
        final.append("^");

        for (i in 0 until 6) {
            val pday = if (i > 0) days[i - 1] else null;
            var event = days[i]!!.test_describe_cmpr(pday, sar, tar, rar, nulltimetable_day);
            final.append(event);
            final.append("^");
        }

        for (i in 0 until 6) {
            val pday = days[i];
            val event = days[i+6]!!.test_describe_cmpr(pday, sar, tar, rar, nulltimetable_day);
            final.append(event);
            final.append("^");
        }

        var output: String = final.toString();
        for (i in 0 until 1) {
            output = compress_94(output)
        }
        val msg_arr = NdefMessage(
            NdefRecord.createMime(
                "application/vnd.com.glorboflorbo.focusfinder.friend",
                output.toByteArray()
            )
        ).toByteArray();
        current_nmsg =
            ByteBuffer.allocate(2).putShort(msg_arr.size.toShort()).array().plus(msg_arr);

        current_share_name = person_name;
        current_share = output;

        val bm = MultiFormatWriter().encode(
            output, BarcodeFormat.QR_CODE, 0, 0, mapOf(
                EncodeHintType.ERROR_CORRECTION to
                        ErrorCorrectionLevel.M, EncodeHintType.MARGIN to 0
            )
        );

        val rec = bm.enclosingRectangle;
        val b_left = rec[0];
        val b_top = rec[1];
        val b_width = rec[2];
        val b_height = rec[3];

        //Log.println(Log.DEBUG, "ltwh", "$b_left $b_top $b_width $b_height");

        val dw: Drawable = object : Drawable() {
            private val black_paint: Paint = Paint().apply { setARGB(255, 0, 0, 0) }
            private val white_paint: Paint = Paint().apply { setARGB(255, 255, 255, 255) }
            override fun draw(p0: Canvas) {
                val width: Int = bounds.width()
                val height: Int = bounds.height()
                val offx = Math.min(width, height).toFloat() / (b_width + 20);
                val offy = Math.min(width, height).toFloat() / (b_height + 20);
                //val radius: Float = Math.min(width, height).toFloat() / 300f;

                val mx = (width.toFloat() - offx * (b_width + 10)) / (2 * offx);
                val my = (height.toFloat() - offy * (b_height + 10)) / (4 * offy);

                p0.drawRoundRect(
                    mx * offx,
                    my * offy,
                    offx * (b_width + 10 + mx),
                    offy * (b_height + 10 + my),
                    100f,
                    100f,
                    white_paint
                );

                for (y in 0 until b_height) {
                    for (x in 0 until b_width) {
                        val bit = bm.get(x + b_left, y + b_top);
                        if (bit)
                            p0.drawRect(
                                (x + mx + 5) * offx,
                                (y + my + 5) * offy,
                                (x + mx + 6) * offx,
                                (y + my + 6) * offy,
                                black_paint
                            );
                        //p0.drawCircle(x * off, y * off, radius, black_paint);
                    }
                }
            }

            override fun getOpacity(): Int {
                return PixelFormat.OPAQUE;
            }

            override fun setAlpha(p0: Int) {

            }

            override fun setColorFilter(p0: ColorFilter?) {

            }

        }

        val view = findViewById<ImageView>(R.id.imageView3);
        view.setImageDrawable(dw);

        val she = findViewById<Button>(R.id.shareexit);
        she.setOnClickListener {
            current_share = null;
            current_share_name = null;
            current_nmsg = null;
            //if(hce_supported)
            //    stopService(Intent(this, focus_nfc_service::class.java))

            disable_nfc(true);

            init_login_nt();
            ui_timetable_both();
        }

        val shs = findViewById<Button>(R.id.sharefile);
        shs.setOnClickListener {
            do_share(output, final);
        }
        if (!hce_supported)
            return;

        enable_nfc();
        //    startService(Intent(this, focus_nfc_service::class.java));

        //val ndef = NdefRecord.createMime("application/vnd.com.glorboflorbo.focusfinder.friend", output.toByteArray());
        //val nmes = NdefMessage(ndef);
        //nmes.toByteArray();
        //Log.println(Log.DEBUG, "start", "service (hopefully) started");
        //if(res != null)
        //    Log.println(Log.DEBUG, "ress", "got back ${res.flattenToString()}");
    }

    fun do_share(output: String, final: StringBuilder) {
        val tur: Uri = "content://io.github.shorttuxgit.focusfinder/${Uri.encode(person_name ?: "timetable")}.fff".toUri();
        val sh_intent = Intent(Intent.ACTION_SEND)
        sh_intent.type = "text/plain";
        sh_intent.putExtra(Intent.EXTRA_STREAM, tur);
        sh_intent.clipData = ClipData.newRawUri("Attachment", tur);
        sh_intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

        val ci = Intent.createChooser(sh_intent, "Share via");
        ci.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(ci);
        //var cp : ClipData = ClipData.newPlainText("Timetable Share", output);
    }


    fun day_to_sdfmt(dm: Int): SimpleDateFormat {
        var sdfmt = when (dm % 10) {
            1 -> sdfmt1;
            2 -> sdfmt2;
            3 -> sdfmt3;
            else -> {
                sdfmt4; }
        }
        if (dm >= 11 && dm <= 13)
            sdfmt = sdfmt4;
        return sdfmt;
    }

    inner class surfaceview_graph(
        sv : SurfaceView
    ) : SurfaceHolder.Callback
    {
        var sh : SurfaceHolder = sv.holder;
        val fg_paint : Paint = when((resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES)
        {
            true -> Paint().apply { setARGB(255, 255, 255, 255) }
            false -> Paint().apply { setARGB(255, 0, 0, 0) };
        }
        val fg_dpaint : Paint = when((resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES)
        {
            true -> Paint().apply {
                setARGB(255, 255, 255, 255)
                style = Paint.Style.STROKE;
                pathEffect = DashPathEffect(floatArrayOf(5f, 5f, 5f, 5f), 0f);
            }
            false -> Paint().apply {
                setARGB(255, 0, 0, 0)
                style = Paint.Style.STROKE;
                pathEffect = DashPathEffect(floatArrayOf(5f, 5f, 5f, 5f), 0f);
            };
        }
        val gr_paint : Paint = Paint().apply { setARGB(255, 128, 128, 128) };
        val dpaint = Paint().apply {
            setARGB(255, 128, 128, 128);
            style = Paint.Style.STROKE;
            pathEffect = DashPathEffect(floatArrayOf(5f, 5f, 5f, 5f), 0f);
        };
        val hg_paint : Paint = Paint().apply {
            setARGB(255, 87, 170, 247);
            style = Paint.Style.FILL;
        }

        override fun surfaceChanged(
            p0: SurfaceHolder,
            p1: Int,
            p2: Int,
            p3: Int
        ) {
            sh = p0;
            if(progresses.size <= current_lesson)
                return;
            val lesson = progresses[current_lesson];
            Log.println(Log.DEBUG, "update", "doing");
            val canvas = sh.lockCanvas();
            run {
                val msz = focus_progress_lesson.grades[lesson.grading_id].maxOf {
                    it.length
                };
                val px = (canvas.width / 400f).coerceAtMost(canvas.height / 250f) / 2f;
                val padx = msz * px * 20f;
                val pady = 50f * px;
                fg_paint.textSize = 25f * px;
                hg_paint.strokeWidth = 3f * px;
                canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
                //canvas.drawLine(0f, canvas.height-1f, canvas.width.toFloat(), canvas.height-1f, fg_paint);
                canvas.drawRect(padx, (canvas.height-20f*px-pady), canvas.width.toFloat()-padx, canvas.height-18f*px-pady, fg_paint);
                val ny = focus_progress_lesson.grades[lesson.grading_id].size+1;
                for(i in 0 until ny)
                {
                    val grade = focus_progress_lesson.grade_from_id(lesson.grading_id, i);

                    val bounds = Rect();
                    fg_paint.getTextBounds(grade, 0, grade.length, bounds);

                    val y = ((canvas.height-pady) / (ny+1)) * (i+1) - 1f*px;
                    canvas.drawRect(padx, y, canvas.width.toFloat()-padx, y+2f*px, gr_paint);
                    canvas.drawText(grade, (padx - bounds.width())/2f, y+1f*px + bounds.height()/2f, fg_paint);
                }

                /*val exms = ArrayList(listOf(
                    focus_progress_exam("SAS1", "26/27", "B", "A", "1"),
                    focus_progress_exam("SAS2", "26/27", "C", "B", "1"),
                    focus_progress_exam("SAS3", "26/27", "E", "B", "1"),
                    focus_progress_exam("SAS4", "26/27", "D", "C", "1"),
                    focus_progress_exam("SAS5", "26/27", "U", "C", "1"),
                    focus_progress_exam("SAS6", "26/27", "A", "B", "1"),
                ));*/
                val exms = lesson.exams;

                val width = canvas.width - 2 * padx - 2 * 80f*px;
                val n = exms.size;
                for(i in 0 until n)
                {
                    val w = if (n == 1) width / 2 else ((width*i) / (n-1));
                    val x = w - 1f * px + 80f * px;
                    val y = (canvas.height-pady)-18f * px;

                    canvas.drawRect(x+padx, y, x+2f * px+padx, y+18f * px, fg_paint);

                    val bounds1 = Rect();
                    fg_paint.getTextBounds(exms[i].exam_name, 0, exms[i].exam_name.length, bounds1);

                    fg_paint.isFakeBoldText = true;
                    canvas.drawText(exms[i].exam_name, (x+padx+1) - (bounds1.width()/2f), y+18f * px + pady/2, fg_paint);
                    fg_paint.isFakeBoldText = false;

                    fg_paint.getTextBounds(exms[i].exam_year, 0, exms[i].exam_year.length, bounds1);
                    canvas.drawText(exms[i].exam_year, (x+padx+1) - (bounds1.width()/2f), y+18f * px + pady, fg_paint);

                    canvas.drawLine(x+1f+padx, 20f * px, x+1f * px+padx, y, dpaint);

                    val l = focus_progress_lesson.grade_id(lesson.grading_id, exms[i].grade);
                    val l2 = focus_progress_lesson.grade_id(lesson.grading_id, exms[i].ttg);
                    val py = ((canvas.height-pady) / (ny+1f)) * (l+1f);
                    val pty = ((canvas.height-pady) / (ny+1f)) * (l2+1f);

                    canvas.drawCircle(x+1f * px+padx, pty, 7f * px, gr_paint);
                    canvas.drawCircle(x+1f * px+padx, py, 7f * px, hg_paint);
                    if(i > 0)
                    {
                        val prx = ((width*(i-1)) / (n-1)) - 1f * px + 80f * px;
                        val pl = focus_progress_lesson.grade_id(lesson.grading_id, exms[i-1].grade);
                        val pl2 = focus_progress_lesson.grade_id(lesson.grading_id, exms[i-1].ttg);
                        val pry = ((canvas.height-pady) / (ny+1f)) * (pl+1f);
                        val ptry = ((canvas.height-pady) / (ny+1f)) * (pl2+1f);

                        canvas.drawLine(prx+1f * px+padx, ptry, x+1f * px+padx, pty, fg_dpaint);
                        canvas.drawLine(prx+1f * px+padx, pry, x+1f * px+padx, py, hg_paint);
                    }
                }
            }
            sh.unlockCanvasAndPost(canvas);
        }

        override fun surfaceCreated(p0: SurfaceHolder) {

        }

        override fun surfaceDestroyed(p0: SurfaceHolder) {
            val canvas = p0.lockCanvas();
            canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
            p0.unlockCanvasAndPost(canvas);
        }

    }
    fun update_cpt(cgi : Int, t : String, t2 : String = "", pad : String = "")
    {
        val cg = findViewById<TextView>(cgi);
        if(progresses[current_lesson].exams.isNotEmpty()) {
            cg.visibility = View.VISIBLE;
            val last = progresses[current_lesson].exams.last();
            cg.text = pad + last.get(t) + (if(t2.length>0)(" (${last.get(t2)})")else(""));
        }
        else {
            cg.visibility = View.GONE;
        }
    }
    fun create_table_entry(v : String, p : LinearLayout, l : Int = 1)
    {
        val view = LayoutInflater.from(this).inflate(R.layout.tv_data, p, false) as LinearLayout;
        val tv = view.findViewById<TextView>(R.id.textView21);
        tv.text = v;
        //p.addView(view, view.childCount);
        p.addView(view,
            ViewGroup.LayoutParams(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 75f, resources.displayMetrics).roundToInt() * l, ViewGroup.LayoutParams.MATCH_PARENT)
        );
    }
    abstract class progress_drawable : Drawable()
    {
        @Deprecated("Deprecated in Java",
            ReplaceWith("PixelFormat.OPAQUE", "android.graphics.PixelFormat")
        )
        override fun getOpacity(): Int = PixelFormat.OPAQUE;
        override fun setAlpha(p0: Int) {}
        override fun setColorFilter(p0: ColorFilter?) {}
    }
    fun good_drawable() : Drawable
    {
        return object : progress_drawable()
        {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                strokeWidth = 2f;
                setARGB(0xFF, 78, 157, 108);
                style = Style.FILL_AND_STROKE;
                isAntiAlias = true;
            }
            override fun draw(p0: Canvas) {
                val path = Path();
                val height = bounds.height().toFloat();
                val width = bounds.width().toFloat();
                path.fillType = Path.FillType.EVEN_ODD;
                path.moveTo(width*(2f/8f), height*(5f/8f));
                path.lineTo(width/2f, height*(3f/8f));
                path.lineTo(width*(6f/8f), height*(5f/8f));
                path.lineTo(width*(2f/8f), height*(5f/8f));
                path.close();

                p0.drawPath(path, paint);
            }
        }
    }
    fun neutral_drawable() : Drawable
    {
        return object : progress_drawable()
        {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                strokeWidth = 2f;
                setARGB(0xFF, 128, 128, 128);
                style = Style.FILL_AND_STROKE;
                isAntiAlias = true;
            }
            override fun draw(p0: Canvas) {
                val path = Path();
                val height = bounds.height().toFloat();
                val width = bounds.width().toFloat();
                path.fillType = Path.FillType.EVEN_ODD;
                path.moveTo(width*(2f/8f), height*(17f/32f));
                path.lineTo(width*(2f/8f), height*(15f/32f));
                path.lineTo(width*(6f/8f), height*(15f/32f));
                path.lineTo(width*(6f/8f), height*(17f/32f));
                path.lineTo(width*(2f/8f), height*(17f/32f));
                path.close();

                p0.drawPath(path, paint);
            }
        }
    }
    fun bad_drawable() : Drawable
    {
        return object : progress_drawable()
        {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                strokeWidth = 2f;
                setARGB(0xFF, 0x77, 0x33, 0x3B);
                style = Style.FILL_AND_STROKE;
                isAntiAlias = true;
            }
            override fun draw(p0: Canvas) {
                val path = Path();
                val height = bounds.height().toFloat();
                val width = bounds.width().toFloat();
                path.fillType = Path.FillType.EVEN_ODD;
                path.moveTo(width*(2f/8f), height*(3f/8f));
                path.lineTo(width/2f, height*(5f/8f));
                path.lineTo(width*(6f/8f), height*(3f/8f));
                path.lineTo(width*(2f/8f), height*(3f/8f));
                path.close();

                p0.drawPath(path, paint);
            }
        }
    }
    fun progress_draw_graph(update : Boolean)
    {
        Log.println(Log.DEBUG, "mm", "doing");
        val sf = findViewById<SurfaceView>(R.id.surfaceView);
        sf.setZOrderOnTop(true);
        if(!update)
            sf.holder.addCallback(surfaceview_graph(sf));
        sf.holder.setFormat(PixelFormat.TRANSPARENT);
        if(update) {
            sf.holder.setFixedSize(sf.width - 1, sf.height - 1)
            sf.post {
                sf.holder.setSizeFromLayout();
            }
        }
        findViewById<ScrollView>(R.id.scroll_data).visibility = View.VISIBLE;

        update_cpt(R.id.current_grade, "grade_tbl");
        update_cpt(R.id.current_commit, "commit_tbl");
        update_cpt(R.id.target_grade, "ttg_tbl");
        update_cpt(R.id.textView15, "exam_name", "exam_year", "Current data from ");

        if(current_lesson >= progresses.size)
        {
            findViewById<HorizontalScrollView>(R.id.hsv_raw).visibility = View.GONE;
            return;
        }
        val lesson = progresses[current_lesson];
        val ny = focus_progress_lesson.grades[lesson.grading_id].size+1;

        /*val exms = ArrayList(listOf(
            focus_progress_exam("SAS1", "26/27", "B", "A", "1"),
            focus_progress_exam("SAS2", "26/27", "C", "B", "1"),
            focus_progress_exam("SAS3", "26/27", "E", "B", "1"),
            focus_progress_exam("SAS4", "26/27", "D", "C", "1"),
            focus_progress_exam("SAS5", "26/27", "U", "C", "1"),
            focus_progress_exam("SAS6", "26/27", "A", "B", "1"),
        ));*/
        val exms = lesson.exams;

        if(exms.isNotEmpty())
        {
            // TableLayouts are fucking awful
            // Why the fuck is the first TableRow taking up half the screen???, what a piece of shit
            // LinearLayout >> TableLayout
            val grd : Int;
            if(exms.size > 1)
                grd = (focus_progress_lesson.grade_id(lesson.grading_id, exms[exms.size-1].grade) - focus_progress_lesson.grade_id(lesson.grading_id, exms[exms.size-2].grade)).let {
                    if(it < 0) 1 else if(it > 0) -1 else 0
                };
            else
                grd = 0

            //findViewById<TextView>(R.id.imageView6).text = grd;
            findViewById<ImageView>(R.id.imageView6).setImageDrawable(when(grd)
            {
                -1 -> bad_drawable();
                1 -> good_drawable();
                else -> neutral_drawable();
            });

            val gradesyrs = exms.map { it.grade_tbl to it.exam_year }.unzip();
            val grades = gradesyrs.first;
            val ex_com = exms.map { it.exam_name to it.commit_tbl }.unzip();
            val examns = ex_com.first;
            val commits = ex_com.second;
            val ttg = exms.map {it.ttg_tbl};
            val yrs = gradesyrs.second.groupingBy { it }.eachCount();

            findViewById<HorizontalScrollView>(R.id.hsv_raw).visibility = View.VISIBLE;
            val tl = findViewById<LinearLayout>(R.id.tl_raw);
            var tbr = 0;
            for(vwc in tl.children)
            {
                if(vwc.javaClass != LinearLayout::class.java)
                    continue;
                val row = vwc as LinearLayout;
                if(row.childCount > 2)
                    row.removeViews(2, row.childCount-2);

                when(tbr)
                {
                    0 -> {
                        for (yr in yrs)
                            create_table_entry(yr.key, row, yr.value);
                    }
                    1 -> {
                        for(exn in examns)
                            create_table_entry(exn, row);
                    }
                    2 -> {
                        for(gr in grades)
                            create_table_entry(gr, row);
                    }
                    3 -> {
                        for(tg in ttg)
                            create_table_entry(tg, row);
                    }
                    4 -> {
                        for(commit in commits)
                            create_table_entry(commit, row);
                    }
                }
                tbr++;
            }
        }
        else
        {
            findViewById<HorizontalScrollView>(R.id.hsv_raw).visibility = View.GONE;
        }
    }
    @SuppressLint("ClickableViewAccessibility")
    fun progress_update()
    {
        setTitle("Progress")
        val savedProgressLesson = shared_prefs?.getString("progress_selected_lesson", null)
        current_lesson = savedProgressLesson?.let { saved ->
            progresses.indexOfFirst { it.lesson_name == saved }.takeIf { it >= 0 }
        } ?: 0

        val tl_lessons = findViewById<TabLayout>(R.id.tl_lessons);
        tl_lessons.removeAllTabs();

        tl_lessons.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(p0: TabLayout.Tab?) {
                current_lesson = tl_lessons.selectedTabPosition;
                (p0?.customView as? TextView)?.setTextColor(getColor(R.color.accent))
                progresses.getOrNull(current_lesson)?.let { selected ->
                    shared_prefs?.edit()?.putString("progress_selected_lesson", selected.lesson_name)?.apply()
                }
                progress_draw_graph(true);
            }

            override fun onTabUnselected(p0: TabLayout.Tab?) {
                (p0?.customView as? TextView)?.setTextColor(getColor(R.color.text_secondary))
            }

            override fun onTabReselected(p0: TabLayout.Tab?) {

            }
        })

        val scv = findViewById<ScrollView>(R.id.scroll_data);
        scv.setOnTouchListener(object : gesture_swipe(this) {
            override fun onClick(e: MotionEvent) {
                if(e.x < scv.width/8)
                    decr_lesson();
                else if(e.x > (scv.width*7) / 8)
                    incr_lesson();
            }
            override fun onSwipeRight() {
                decr_lesson();
            }

            override fun onDoubleClick(e : MotionEvent) {
            }

            override fun onSwipeLeft() {
                incr_lesson();
            }

            fun decr_lesson()
            {
                if(current_lesson > 0)
                {
                    current_lesson--;
                    val p = tl_lessons.getTabAt(current_lesson)!!;
                    p.select();
                    progress_draw_graph(true);
                }
            }
            fun incr_lesson()
            {
                if(current_lesson < (progresses.size-1))
                {
                    current_lesson++;
                    val p = tl_lessons.getTabAt(current_lesson)!!;
                    p.select();
                    progress_draw_graph(true);
                }
            }
        })

        for(p in progresses) {
            val lesson = p.lesson_name;
            val tab = tl_lessons.newTab();
            val view = TextView(this);
            view.text = lesson;
            view.setTextColor(resources.getColor(R.color.text_secondary, this.theme));
            TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                view, 1, 120, 1, TypedValue.COMPLEX_UNIT_DIP
            );
            view.gravity = Gravity.CENTER;
            view.maxLines = 2;
            tab.setCustomView(view);
            tl_lessons.addTab(tab);
        }

        if(progresses.size > 0)
        {
            val p = tl_lessons.getTabAt(current_lesson)!!;
            p.select();
            (p.customView as? TextView)?.setTextColor(getColor(R.color.accent))
        }

        val sf = findViewById<SurfaceView>(R.id.surfaceView);
        if(progresses.isNotEmpty())
            progress_draw_graph(false);
        else {
            findViewById<ScrollView>(R.id.scroll_data).visibility = View.GONE;
        }

        initialise_menu_spinner("Progress", findViewById<AppCompatSpinner>(R.id.pmspinner));
    }
    fun flashcards_matrix(decks : ArrayList<flashcard_deck>) : MatrixCursor
    {
        val cols = arrayOf("_id", "text");
        val matrix_cursor = MatrixCursor(cols);
        decks.forEachIndexed { index, deck ->
            matrix_cursor.addRow(arrayOf(index, deck))
        }
        return matrix_cursor;
    }
    data class flashcard_context(
        val decks : ArrayList<flashcard_deck>,
        val stacks : flashcard_stacks,
        val todays : ArrayList<flashcard_entry>,
        val overall_stats : ArrayList<flashcard_stats>
    )
    fun generic_flashcard_chooser(fctx : flashcard_context, choose : (pos : Int) -> Unit)
    {
        val result = findViewById<RecyclerView>(R.id.deck_list_res);

        var ly : LinearLayoutManager = LinearLayoutManager(this);
        result.layoutManager = ly;
        val did = DividerItemDecoration(this, ly.orientation);
        val drw = GradientDrawable();
        drw.setSize(1, TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 1f, resources.displayMetrics).roundToInt());
        drw.setColor(resources.getColor(R.color.separator, null));
        did.setDrawable(drw);
        result.addItemDecoration(did);

        val cursor = flashcards_matrix(fctx.decks);
        val deck_list_adapt = deck_list_adapter(this, cursor, fctx.decks);

        val deck_adapt = object : flashcard_deck_list_adapter(this, fctx.decks, 2) {
            override fun select_card(pos: Int) {
                choose(pos);
            }
        };
        result.adapter = deck_adapt;

        val search = findViewById<SearchView>(R.id.search_list);
        search.isIconifiedByDefault = false;

        search.suggestionsAdapter = deck_list_adapt
        search.setOnSuggestionListener(object : SearchView.OnSuggestionListener {
            override fun onSuggestionClick(p0: Int): Boolean {
                val str = fctx.decks[p0];
                search.setQuery(str.deck_name, true);
                return true;
            }

            override fun onSuggestionSelect(p0: Int): Boolean {
                return false;
            }

        })

        search.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextChange(p0: String?): Boolean {
                val text = p0 ?: "";
                deck_adapt.update_query(text);
                return false;
            }

            override fun onQueryTextSubmit(p0: String?): Boolean {
                // lolol
                return true;
            }
        })

        val back = findViewById<AppCompatButton>(R.id.back_button);
        back.setOnClickListener {
            set_ContentView(R.layout.activity_flashcards);
            flashcards_resume(fctx);
        }
    }
    fun card_not_today(stack_id : Int, act_today : Long) : Boolean
    {
        val today = gregorians_today();
        return when(stack_id) {
            0 -> today != act_today;
            1 -> (today / 2) != (act_today / 2);
            2 -> (today/7) != (act_today/7);
            else -> true;
        }
    }
    fun update_stacks(stacks : flashcard_stacks)
    {
        shared_prefs?.edit {
            putString("flashcard_stacks", Gson().toJson(stacks));
        }
    }
    fun unadd_deck(deck : flashcard_deck, fctx : flashcard_context)
    {
        if(!deck.in_sdeck)
            return;
        deck.in_sdeck = false;
        deck.deck_cards.list.forEachIndexed { i, card ->
            val stack = fctx.stacks.stacks[card.sdeck_id];
            stack.cards.remove(
                card.id
            );
            fctx.todays.remove(
                card
            )
            card.sdeck_id = -1;
        }
        update_stacks(fctx.stacks);
    }
    fun update_deck_stats(stats : List<flashcard_stats>, delta : Long, d1 : Int, d2 : Int, d3 : Int, d4 : Int, d5 : Int) : List<flashcard_stats>
    {
        val today = gregorians_today();
        if(stats.getOrNull(0)?.today != today)
        {
            val item = flashcard_stats(d1, d2, d3, d4, d5, 1, today, delta)
            if(stats.size >= 7) {
                Collections.rotate(stats, 1);
                return stats.toMutableList().apply {
                    this[0] = item;
                };
            }
            else
                return listOf(item) + stats;
        }
        stats[0].cf_1_cnt += d1;
        stats[0].cf_2_cnt += d2;
        stats[0].cf_3_cnt += d3;
        stats[0].cf_4_cnt += d4;
        stats[0].cf_5_cnt += d5;
        stats[0].time += delta;
        stats[0].done += 1;
        return stats;
    }
    fun update_overall_stats(fctx : flashcard_context, delta : Long, d1 : Int, d2 : Int, d3 : Int, d4 : Int, d5 : Int, num : Int)
    {
        val today = gregorians_today();
        if(fctx.overall_stats.getOrNull(0)?.today != today)
        {
            fctx.overall_stats.add(0, flashcard_stats(d1, d2, d3, d4, d5, num, today, delta));
            while(fctx.overall_stats.size > 7)
                fctx.overall_stats.removeAt(fctx.overall_stats.size-1);

            shared_prefs?.edit {
                putString("flashcard_stats", flashcard_converter().stats_list_to_string(fctx.overall_stats));
            }
            return;
        }
        fctx.overall_stats[0].cf_1_cnt += d1;
        fctx.overall_stats[0].cf_2_cnt += d2;
        fctx.overall_stats[0].cf_3_cnt += d3;
        fctx.overall_stats[0].cf_4_cnt += d4;
        fctx.overall_stats[0].cf_5_cnt += d5;
        fctx.overall_stats[0].time += delta;
        fctx.overall_stats[0].done += num;

        shared_prefs?.edit {
            putString("flashcard_stats", flashcard_converter().stats_list_to_string(fctx.overall_stats));
        }
    }
    data class operinfo(var span : Any, var start : Int, var end : Int);
    fun apply_children_one(me : List<Any>, opers : List<flashcard_maths_op>, sb2 : StringBuilder, spans : ArrayList<operinfo>, px : Float, trim_do : Boolean, sctx : opers_styling_context) : StringBuilder
    {
        var sb = sb2;
        if(trim_do)
            sb = StringBuilder(sb.trim());
        val str = sb.length;
        val sts = handle_opers(opers, px, sctx);
        if(sts.first.isEmpty())
            return sb;

        sb.append(sts.first);
        sb = StringBuilder(sb.trim());

        val str_e = sb.length;

        for(m in me)
            spans.add(operinfo(m, str, str_e));
        if(sts.second != null) {
            for (vi in sts.second)
            {
                vi.end += str;
                vi.start += str;

                spans.add(vi);
            }
        }
        sb.append(" ");
        return sb;
    }
    fun handle_opers(ops : List<flashcard_maths_op>, px : Float, sctx : opers_styling_context) : Pair<String, List<operinfo>?>
    {
        val spans = ArrayList<operinfo>();
        var sb = StringBuilder();
        for(op in ops) {

            val ch = flashcard_deck_maths.maths_info[op.id]!!;
            if(ch.first == 0)
            {
                when(op.id)
                {
                    flashcard_maths_id.MATHS_COLON, flashcard_maths_id.MATHS_COMMA -> {
                        val sbl = sb.length;
                        sb = StringBuilder(sb.trim());
                        if(sbl != sb.length)
                            sb.append("\u200A");
                        sb.append(ch.third);
                        sb.append(" ");
                    }
                    else -> {
                        sb.append(ch.third);
                        sb.append(" ");
                    }
                }
                continue;
            }
            when (op.id) {
                flashcard_maths_id.MATHS_POW -> {
                    //val sp = RelativeSizeSpan(0.6f);
                    val ss = maths_script_span(true, 0.6f, 0.7f, px*2f);
                    //val ss = SuperscriptSpan();
                    val st = sb.length;

                    sb = apply_children_one(emptyList(), op.opers_1, sb, spans, px, false, sctx);

                    var sb_e = sb.trim().length.coerceAtLeast(st);
                    ss.set_separate(sb_e-st);
                    Log.println(Log.DEBUG, "tag", "${sb}, ${sb.length}, ${sb_e-st}");

                    sb = apply_children_one(emptyList(), op.opers_2, sb, spans, px, true, sctx);

                    val et = sb.trim().length.coerceAtLeast(st);
                    Log.println(Log.DEBUG, "tag", "${sb}, ${sb.length}, ${et-st}");

                    ss.set_ending(et-st);
                    spans.add(operinfo(ss, st, et));
                }

                flashcard_maths_id.MATHS_SUBSCRIPT -> {
                    //val sp = RelativeSizeSpan(0.6f);
                    val ss = maths_script_span(false, 0.6f, 0.5f, px*2f);
                    //val ss = SubscriptSpan();

                    sb = apply_children_one(listOf(ss), op.opers_1, sb, spans, px, true, sctx);
                }

                flashcard_maths_id.MATHS_BAR -> {
                    val rs = barstyle_span(sctx.centred, px);

                    sb = apply_children_one(listOf(rs), op.opers_1, sb, spans, px, false, sctx);
                }

                flashcard_maths_id.MATHS_FRACT -> {
                    val mx = matrix_col_span(1, 5f*px,
                        matrix_col_separator.FRACTION_DIVIDE, px);

                    val st = sb.length;
                    var sb_s: Int = sb.length;
                    sb = apply_children_one(
                        emptyList(),
                        op.opers_1,
                        sb,
                        spans,
                        px,
                        false,
                        sctx
                    );
                    var sb_e = sb.trim().length.coerceAtLeast(sb_s);
                    mx.add_col_range(sb_s-st, sb_e-st);

                    sb_s = sb_e;
                    sb = apply_children_one(
                        emptyList(),
                        op.opers_2,
                        sb,
                        spans,
                        px,
                        true,
                        sctx
                    );
                    sb_e = sb.trim().length.coerceAtLeast(sb_s);
                    mx.add_col_range(sb_s-st, sb_e-st);

                    val et = sb.trim().length.coerceAtLeast(st);
                    spans.add(operinfo(mx, st, et));
                }

                flashcard_maths_id.MATHS_MATRIX, flashcard_maths_id.MATHS_DET -> {
                    val sep = if(op.id == flashcard_maths_id.MATHS_MATRIX) matrix_col_separator.MATRIX_SQUARE else matrix_col_separator.MATRIX_DET;
                    val mx = matrix_col_span(op.matrix_data!!.num_cols, 15f*px,
                        sep, 2*px);

                    val st = sb.length;
                    var trim = false;
                    var psb_s = -1;
                    for(j in 0 until op.matrix_data!!.num_cols) {
                        for (i in op.matrix_data!!.rows.indices) {
                            val sb_s: Int;
                            if (trim)
                                sb_s = sb.trim().length.coerceAtLeast(psb_s);
                            else
                                sb_s = sb.length;
                            sb = apply_children_one(
                                emptyList(),
                                op.matrix_data!!.get_by_row_col(i, j),
                                sb,
                                spans,
                                px,
                                trim,
                                sctx
                            );
                            val sb_e = sb.trim().length.coerceAtLeast(sb_s);
                            mx.add_col_range(sb_s-st, sb_e-st);
                            trim = true;
                            psb_s = sb_e;
                            Log.println(Log.DEBUG, "migobl", "liset : ${sb_s} => ${sb_e}");
                        }
                    }
                    val et = sb.trim().length.coerceAtLeast(st);
                    Log.println(Log.DEBUG, "gobl", "set : ${st} => ${et}");
                    spans.add(operinfo(mx, st, et));
                }

                flashcard_maths_id.MATHS_IDENT -> {
                    sb.append(op.maths_ident());
                    sb.append(" ");
                }

                else -> {};
            }
        }
        return sb.trim().toString() to spans.toList();
    }
    data class opers_styling_context(var bar_depth : Int, var centred : Boolean);
    fun update_flashcard(flashcard : flashcard_entry, answer : Boolean, fctx : flashcard_context? = null)
    {
        val text = findViewById<TextView>(R.id.textView29);
        val textd = if(answer) flashcard.answer else flashcard.question;
        val spand = if(answer) flashcard.acard_spans else flashcard.qcard_spans;

        //if(answer)
            //text.gravity = Gravity.LEFT or Gravity.TOP;
        //else
        val centred = answer && flashcard.answer_centred || !answer && flashcard.question_centred;
        if(centred)
            text.gravity = Gravity.CENTER;
        else
            text.gravity = Gravity.START or Gravity.TOP;

        val spannable = SpannableStringBuilder(textd);
        var incr = 0;
        val px = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 1f, resources.displayMetrics);

        for(span in spand)
        {
            val span_add = when(span.type)
            {
                span_type.FLASHCARD_SPAN_STYLE -> {
                    val dat = span.data.split(";");
                    val bold = dat[0] == "true";
                    val italic = dat[1] == "true";

                    val smask = (if(bold && italic) Typeface.BOLD_ITALIC else if(bold) Typeface.BOLD else if(italic) Typeface.ITALIC else Typeface.NORMAL);
                    val style = StyleSpan(smask);
                    style;
                }
                span_type.FLASHCARD_SPAN_IMAGE -> {
                    val img_id = span.data.split(";").getOrNull(2);
                    val deck_res = fctx?.decks?.find { it.deck_name == flashcard.id.deck_name }?.svg_resources?.list;
                    val svg_text = if(img_id != null) deck_res?.get(img_id) else null;
                    if(svg_text != null)
                    {
                        val avail = (text.width - text.paddingLeft - text.paddingRight).takeIf { it > 0 }
                            ?: (resources.displayMetrics.widthPixels - (64 * resources.displayMetrics.density).toInt());
                        val d = svg_resource_to_drawable(resources, svg_text, avail);
                        if(d != null)
                            spannable.setSpan(android.text.style.ImageSpan(d, android.text.style.ImageSpan.ALIGN_BOTTOM),
                                span.start_idx + incr, span.end_idx + incr, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    }
                    continue;
                }

                span_type.FLASHCARD_SPAN_POINT -> {
                    val dat = span.data.split(";");
                    val idx = dat[1].toInt();
                    val ordered = dat[0] == "true";

                    val bullet : bullet_span_better;
                    if(!ordered) bullet = bullet_span_better(px*3f, px*8f, px*30f, span.end_idx+incr);
                    else bullet = bullet_span_better(25f*px, px*2f, px*30f, span.end_idx+incr, "${idx+1}.");
                    bullet;
                }

                span_type.FLASHCARD_SPAN_MATHS -> {
                    spannable.replace(span.start_idx+incr, span.end_idx+incr, "");
                    val ll = span.end_idx-span.start_idx;
                    incr -= span.end_idx-span.start_idx;
                    val type = maths_typeface_span(Typeface.SERIF);
                    val dat = flashcard_maths_op.deserialise(span.data);
                    val res = handle_opers(dat, px, opers_styling_context(0, centred));
                    if(res.first.isEmpty())
                        continue;

                    val start = span.start_idx + ll + incr;
                    Log.println(Log.DEBUG, "strt", "${start} => ${spannable.length}");
                    if(start >= spannable.length)
                        spannable.append(res.first);
                    else
                        spannable.insert(start, res.first);
                    incr += res.first.length;
                    Log.println(Log.DEBUG, "datag", "${incr} ${spannable.length} ${res.first.length} ${start} ${span.start_idx} ${span.end_idx}");

                    spannable.setSpan(type, start, span.end_idx+incr, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);

                    if(res.second != null) {
                        for (span in res.second) {
                            Log.println(Log.DEBUG, "tag", "setSpan : ${span.start+start} => ${span.end+start} of ${span.span.javaClass}");
                            spannable.setSpan(
                                span.span,
                                span.start + start,
                                span.end + start,
                                Spanned.SPAN_INCLUSIVE_EXCLUSIVE
                            );
                        }
                    }
                    continue;
                }
            }
            spannable.setSpan(span_add, span.start_idx + incr, span.end_idx + incr, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        }
        Log.println(Log.DEBUG, "spannable: ", spannable.toString());
        text.text = spannable;

        val ll_rate = findViewById<LinearLayout>(R.id.ll_rate);

        if(answer)
        {
            ll_rate.visibility = View.VISIBLE;
        }
        else
        {
            ll_rate.visibility = View.GONE;
        }
    }
    fun todays_stats(fctx : flashcard_context) : flashcard_stats?
    {
        val today = gregorians_today();
        if(fctx.overall_stats.getOrNull(0)?.today != today)
            return null;
        return fctx.overall_stats[0];
    }
    inner class flashcard_stacked_bar(
        sv : SurfaceView,
        val fctx : flashcard_context,
    ) : SurfaceHolder.Callback
    {
        var sh : SurfaceHolder = sv.holder;
        val colour_paints = arrayOf(
            Paint().apply {
                color = resources.getColor(R.color.colour_1, theme);
            },
            Paint().apply {
                color = resources.getColor(R.color.colour_2, theme);
            },
            Paint().apply {
                color = resources.getColor(R.color.colour_3, theme);
            },
            Paint().apply {
                color = resources.getColor(R.color.colour_4, theme);
            },
            Paint().apply {
                color = resources.getColor(R.color.colour_5, theme);
            },
        )
        val fg_paint : Paint = when((resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES)
        {
            true -> Paint().apply { setARGB(255, 255, 255, 255) }
            false -> Paint().apply { setARGB(255, 0, 0, 0) };
        }
        val fg_dpaint : Paint = when((resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES)
        {
            true -> Paint().apply {
                setARGB(255, 255, 255, 255)
                style = Paint.Style.STROKE;
                pathEffect = DashPathEffect(floatArrayOf(5f, 5f, 5f, 5f), 0f);
            }
            false -> Paint().apply {
                setARGB(255, 0, 0, 0)
                style = Paint.Style.STROKE;
                pathEffect = DashPathEffect(floatArrayOf(5f, 5f, 5f, 5f), 0f);
            };
        }
        val gr_paint : Paint = Paint().apply { setARGB(255, 128, 128, 128) };
        val dpaint = Paint().apply {
            setARGB(255, 128, 128, 128);
            style = Paint.Style.STROKE;
            pathEffect = DashPathEffect(floatArrayOf(5f, 5f, 5f, 5f), 0f);
        };
        val hg_paint : Paint = Paint().apply {
            setARGB(255, 87, 170, 247);
            style = Paint.Style.FILL;
        }

        val g_paint : Paint = Paint().apply {
            setARGB(255, 0x3A, 0x62, 0x4C);
            style = Paint.Style.STROKE;
            pathEffect = DashPathEffect(floatArrayOf(5f, 5f, 5f, 5f), 0f);
        }
        fun best_divisor(v1 : Int) : Int
        {
            return (ceil(v1.toDouble() / 10)).toInt().coerceAtLeast(1);
        }
        override fun surfaceChanged(
            p0: SurfaceHolder,
            p1: Int,
            p2: Int,
            p3: Int
        ) {
            sh = p0;
            Log.println(Log.DEBUG, "update", "doing");
            val canvas = sh.lockCanvas();
            run {
                val max_cnt = fctx.overall_stats.maxOf { it.done }.coerceAtLeast(0);
                val msz = "$max_cnt".length;
                val px = (canvas.width / 400f).coerceAtMost(canvas.height / 250f) / 2f;
                val padx = msz * px * 40f;
                val pady = 75f * px;
                fg_paint.textSize = 25f * px;
                hg_paint.strokeWidth = 3f * px;
                g_paint.strokeWidth = 3f * px;
                canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
                //canvas.drawLine(0f, canvas.height-1f, canvas.width.toFloat(), canvas.height-1f, fg_paint);
                canvas.drawRect(padx, (canvas.height-20f*px-pady), canvas.width.toFloat()-padx, canvas.height-18f*px-pady, fg_paint);
                val ny = 10;
                val incr = best_divisor(max_cnt);
                val high = incr * 10;
                for(i in 0 until ny)
                {
                    val stat = (ny-i) * incr;
                    val text = "$stat";

                    val bounds = Rect();
                    fg_paint.getTextBounds(text, 0, text.length, bounds);

                    val y = ((canvas.height-20f*px-pady) / (ny+1)) * (i+1) - 1f*px;
                    canvas.drawRect(padx, y, canvas.width.toFloat()-padx, y+2f*px, gr_paint);
                    canvas.drawText(text, (padx - bounds.width())/2f, y+1f*px + bounds.height()/2f, fg_paint);
                }
                fg_paint.textSize = 15f * px;
                val width = canvas.width - 2 * padx - 2 * 80f*px;
                val n = 7;
                for(i in 0 until n)
                {
                    val item = fctx.overall_stats.getOrNull(6-i);
                    val w = ((width*i) / (n-1));
                    val x = w - 1f * px + 80f * px;
                    val y = (canvas.height-pady)-18f * px;

                    canvas.drawRect(x+padx, y, x+2f * px+padx, y+18f * px, fg_paint);
                    canvas.drawLine(x+1f+padx, 20f * px, x+1f * px+padx, y, dpaint);

                    if(item == null)
                        continue;
                    val greg = create_gregorian();
                    greg.timeInMillis = item.today * 24 * 60 * 60 * 1000;
                    val date_txt = fc_sdf.format(greg.time);
                    
                    val cnt_str = "${item.done}";

                    val time_str = item.time.toDuration(DurationUnit.SECONDS).toString();

                    val bounds1 = Rect();
                    fg_paint.getTextBounds(date_txt, 0, date_txt.length, bounds1);

                    fg_paint.isFakeBoldText = true;
                    canvas.drawText(date_txt, (x+padx+1*px) - (bounds1.width()/2f), y+18f * px + pady/3, fg_paint);
                    fg_paint.isFakeBoldText = false;

                    fg_paint.getTextBounds(cnt_str, 0, cnt_str.length, bounds1);
                    canvas.drawText(cnt_str, (x+padx+1*px) - (bounds1.width()/2f), y+18f * px + pady/3*2f, fg_paint);

                    fg_paint.getTextBounds(time_str, 0, time_str.length, bounds1);
                    canvas.drawText(time_str, (x+padx+1*px) - (bounds1.width()/2f), y+18f * px + pady, fg_paint);
                    val dar = arrayOf(
                        item.cf_1_cnt, item.cf_2_cnt, item.cf_3_cnt,
                        item.cf_4_cnt, item.cf_5_cnt
                    );
                    val b_top = ((canvas.height-20f*px-pady) / (ny+1)) * (1) - 1f*px;
                    val b_bot = y-2f*px;
                    val b_height = (b_top) - (b_bot);

                    var ys = b_bot;
                    for(i in 0 until 5)
                    {
                        val d = dar[i];
                        if(d <= 0)
                            continue;

                        val pcn = d.toFloat() / high;
                        val ye = ys + b_height * pcn;
                        canvas.drawRect((x+padx+1*px)-20f*px, ys, (x+padx+1*px)+20f*px, ye, colour_paints[i]);
                        ys = ye;
                    }
                }
            }
            sh.unlockCanvasAndPost(canvas);
        }

        override fun surfaceCreated(p0: SurfaceHolder) {

        }

        override fun surfaceDestroyed(p0: SurfaceHolder) {
            val canvas = p0.lockCanvas();
            canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
            p0.unlockCanvasAndPost(canvas);
        }

    }
    fun do_flashcard_stats(fctx : flashcard_context)
    {
        val back = findViewById<AppCompatButton>(R.id.back_button);
        back.setOnClickListener {
            set_ContentView(R.layout.activity_flashcards);
            flashcards_resume(fctx);
        }

        val stats = todays_stats(fctx);

        val done_today = findViewById<TextView>(R.id.textView34);
        done_today.text = (stats?.done ?: 0).toString();
        val due_today = findViewById<TextView>(R.id.textView36);
        due_today.text = fctx.todays.size.toString();

        findViewById<TextView>(R.id.textView39).text = (stats?.cf_1_cnt ?: 0).toString();
        findViewById<TextView>(R.id.textView41).text = (stats?.cf_2_cnt ?: 0).toString();
        findViewById<TextView>(R.id.textView42).text = (stats?.cf_3_cnt ?: 0).toString();
        findViewById<TextView>(R.id.textView43).text = (stats?.cf_4_cnt ?: 0).toString();
        findViewById<TextView>(R.id.textView44).text = (stats?.cf_5_cnt ?: 0).toString();

        val sf = findViewById<SurfaceView>(R.id.surfaceView2);
        sf.setZOrderOnTop(true);
        sf.holder.addCallback(flashcard_stacked_bar(sf, fctx));
        sf.holder.setFormat(PixelFormat.TRANSPARENT);
    }
    @SuppressLint("ClickableViewAccessibility")
    fun flashcard_test(fctx : flashcard_context, list : List<flashcard_entry>?, cnt : Int, callback : (ArrayList<Triple<Int, Int, Long>>, Boolean, Long) -> Unit)
    {
        var circles = arrayOf(
            findViewById<ImageView>(R.id.imageView7),findViewById<ImageView>(R.id.imageView8),
            findViewById<ImageView>(R.id.imageView9),findViewById<ImageView>(R.id.imageView10),
            findViewById<ImageView>(R.id.imageView11),findViewById<ImageView>(R.id.imageView12),
            findViewById<ImageView>(R.id.imageView13),findViewById<ImageView>(R.id.imageView14),
            findViewById<ImageView>(R.id.imageView15),findViewById<ImageView>(R.id.imageView16),
        )
        for(i in 0 until cnt)
            circles[i].visibility = View.VISIBLE;
        for(i in cnt until 10)
            circles[i].visibility = View.GONE;

        val ftxt = findViewById<TextView>(R.id.textView28);
        ftxt.text = "1/$cnt - Tap flashcard to reveal answer";
        val tim = findViewById<TextView>(R.id.textView30);
        tim.text = "0s";
        var time = 0L;
        var finalised_time = 0L;
        val timer = Timer();
        timer.schedule(object : TimerTask() {
            override fun run() {
                time++;
                runOnUiThread {
                    tim.text = time.toDuration(DurationUnit.SECONDS).toString();
                }
            }
        }, 1000, 1000);

        val res = ArrayList<Triple<Int, Int, Long>>();

        val back = findViewById<AppCompatButton>(R.id.back_button);
        back.setOnClickListener {
            timer.cancel();
            callback(res, false, finalised_time);
        }
        var current_card = 0;
        var cc_start = time;
        val maxcnt = list?.size ?: fctx.todays.size;
        val ids = Array<Int>(maxcnt.coerceAtMost(100), {it});
        ids.shuffle();

        val scv = findViewById<ScrollView>(R.id.scv_flashcard);
        val flv = findViewById<FrameLayout>(R.id.fl_view);
        flv.cameraDistance = 16000f * resources.displayMetrics.density;

        var answer = false;

        var card = if(list != null) list[ids[current_card]] else fctx.todays[ids[current_card]];

        update_flashcard(card, answer, fctx);

        val oa = AnimatorInflater.loadAnimator(this, R.animator.flip_start);
        oa.setTarget(flv)
        oa.duration = 250;

        val oae = AnimatorInflater.loadAnimator(this, R.animator.flip_end);
        oae.setTarget(flv)
        oae.duration = 250;

        val listener = object : Animator.AnimatorListener {
            override fun onAnimationCancel(animation: Animator) {
            }

            override fun onAnimationEnd(animation: Animator) {
                oae.start();
                update_flashcard(card, answer, fctx);
            }

            override fun onAnimationRepeat(animation: Animator) {
            }

            override fun onAnimationStart(animation: Animator) {
            }

        };
        oa.addListener(listener);

        val scvc = object : scv_click(this) {
            override fun onClick() {
                answer = !answer;
                oa.start();
            }
        };

        scv.setOnTouchListener(scvc);

        val rates = arrayOf(
            findViewById<Button>(R.id.button8), findViewById<Button>(R.id.button9),
            findViewById<Button>(R.id.button10), findViewById<Button>(R.id.button11),
            findViewById<Button>(R.id.button12)
        )

        val colours = arrayOf(
            R.color.colour_1, R.color.colour_2, R.color.colour_3,
            R.color.colour_4, R.color.colour_5
        );

        rates.forEachIndexed { index, button ->
            button.setOnClickListener {
                val delta_diff = (time - cc_start).coerceAtLeast(1);
                cc_start = time;
                res.add(Triple(ids[current_card], index, delta_diff));

                finalised_time = time;
                if(current_card+1 >= cnt)
                {
                    timer.cancel();
                    callback(res, true, finalised_time);
                    return@setOnClickListener;
                }

                circles[current_card].setColorFilter(resources.getColor(colours[index], theme), PorterDuff.Mode.SRC_IN);
                circles[current_card+1].setColorFilter(resources.getColor(R.color.mprimary_70, theme), PorterDuff.Mode.SRC_IN);

                answer = false;
                current_card++;
                ftxt.text = "${current_card+1}/$cnt - Tap flashcard to reveal answer";

                card = if(list != null) list[ids[current_card]] else fctx.todays[ids[current_card]];
                oa.start();
            }
        }
    }
    fun flashcards_list(fctx : flashcard_context)
    {
        val result = findViewById<RecyclerView>(R.id.deck_list_res);

        var ly : LinearLayoutManager = LinearLayoutManager(this);
        result.layoutManager = ly;
        val did = DividerItemDecoration(this, ly.orientation);
        val drw = GradientDrawable();
        drw.setSize(1, TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 1f, resources.displayMetrics).roundToInt());
        drw.setColor(resources.getColor(R.color.separator, null));
        did.setDrawable(drw);
        result.addItemDecoration(did);

        val cursor = flashcards_matrix(fctx.decks);
        val deck_list_adapt = deck_list_adapter(this, cursor, fctx.decks);

        val deck_adapt = object : flashcard_deck_list_adapter(this, fctx.decks, 1) {
            override fun delete_card(pos: Int) {
                val deck = decks[pos];
                decks.removeAt(pos);

                unadd_deck(deck, fctx);

                val data = flashcards_matrix(decks);
                deck_list_adapt.changeCursor(data);

                this.deck_item_removed(pos);
                cache_view?.delete_deck(deck.deck_name);
            }

            override fun modify_card(pos: Int) {

            }

            override fun select_card(pos: Int) {

                val deck = decks[pos];
                if(deck.in_sdeck)
                {
                    AlertDialog.Builder(this.ctx).setTitle("Confirmation")
                        .setMessage("Are you sure you would like to remove this flashcard deck? This will reset all cards back to daily flashcard stack if you ever add back the deck.")
                        .setPositiveButton(android.R.string.ok
                        ) { p0, p1 ->
                            unadd_deck(deck, fctx);
                            this.change_card(pos);
                            cache_view?.insert_deck(deck);
                        }.setNegativeButton(android.R.string.cancel, null).show();
                }
                else
                {
                    deck.in_sdeck = true;
                    deck.deck_cards.list.forEachIndexed { i, card ->
                        card.sdeck_id = 0;
                        card.done_last = -1;
                        fctx.stacks.stacks[0].cards.add(
                            card.id
                        );
                        fctx.todays.add(card);
                    }
                    update_stacks(fctx.stacks);
                    this.change_card(pos);
                    cache_view?.insert_deck(deck);
                }
            }
        };
        result.adapter = deck_adapt;

        val search = findViewById<SearchView>(R.id.search_list);
        search.isIconifiedByDefault = false;

        search.suggestionsAdapter = deck_list_adapt
        search.setOnSuggestionListener(object : SearchView.OnSuggestionListener {
            override fun onSuggestionClick(p0: Int): Boolean {
                val str = fctx.decks[p0];
                search.setQuery(str.deck_name, true);
                return true;
            }

            override fun onSuggestionSelect(p0: Int): Boolean {
                return false;
            }

        })

        search.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextChange(p0: String?): Boolean {
                val text = p0 ?: "";
                deck_adapt.update_query(text);
                return false;
            }

            override fun onQueryTextSubmit(p0: String?): Boolean {
                // lolol
                return true;
            }
        })

        val back = findViewById<AppCompatButton>(R.id.back_button);
        back.setOnClickListener {
            set_ContentView(R.layout.activity_flashcards);
            flashcards_resume(fctx);
        }
    }
    fun flashcard_test_publish(fctx : flashcard_context, list : List<flashcard_entry>?, deck : flashcard_deck?, delta : Long, stats : ArrayList<Triple<Int,Int,Long>>)
    {
        var d1 = 0; var d2 = 0; var d3 = 0; var d4 = 0; var d5 = 0;
        var cnt = stats.size;
        for(stat in stats)
        {
            val idx = stat.first;
            val card = list?.get(idx) ?: fctx.todays[idx];
            if(stat.second > 0)
            {
                if(list != null) {
                    fctx.todays.removeIf {
                        it.id == card.id
                    }
                }else fctx.todays.removeAt(idx);
            };
            val dick = deck ?: fctx.decks.first { it.deck_name == card.id.deck_name };
            val deck = dick.deck_cards.list
            val today = gregorians_today();
            when(stat.second)
            {
                0 -> {
                    d1++;
                    dick.week_data = update_deck_stats(dick.week_data, stat.third, 1, 0, 0, 0, 0);
                    if(card.sdeck_id != 0 && dick.in_sdeck) {
                        fctx.stacks.stacks[card.sdeck_id].cards.remove(card.id);
                        deck[card.id.card_entry].sdeck_id = 0;
                        fctx.stacks.stacks[card.sdeck_id].cards.add(card.id);
                    }
                }
                1 -> {
                    d2++;
                    dick.week_data = update_deck_stats(dick.week_data, stat.third, 0, 1, 0, 0, 0);
                    if(card.sdeck_id != 0 && dick.in_sdeck) {
                        fctx.stacks.stacks[card.sdeck_id].cards.remove(card.id);
                        deck[card.id.card_entry].sdeck_id = deck[card.id.card_entry].sdeck_id.dec().coerceAtLeast(0);
                        fctx.stacks.stacks[card.sdeck_id].cards.add(card.id);
                    }
                    deck[card.id.card_entry].done_last = today;
                }
                2 -> {
                    d3++;
                    dick.week_data = update_deck_stats(dick.week_data, stat.third, 0, 0, 1, 0, 0);
                    deck[card.id.card_entry].done_last = today;
                }
                3, 4 -> {
                    if(stat.second == 3) {
                        dick.week_data = update_deck_stats(dick.week_data, stat.third, 0, 0, 0, 1, 0);
                        d4++
                    } else {
                        dick.week_data = update_deck_stats(dick.week_data, stat.third, 0, 0, 0, 0, 1);
                        d5++
                    };
                    if(card.sdeck_id != 2 && dick.in_sdeck) {
                        fctx.stacks.stacks[card.sdeck_id].cards.remove(card.id);
                        deck[card.id.card_entry].sdeck_id = deck[card.id.card_entry].sdeck_id.inc().coerceAtMost(4);
                        fctx.stacks.stacks[card.sdeck_id].cards.add(card.id);
                    }
                    deck[card.id.card_entry].done_last = today;
                }
            }
            cache_view?.insert_deck(dick);
            if(dick.in_sdeck)
                update_stacks(fctx.stacks);
        }
        update_overall_stats(fctx, delta, d1, d2, d3, d4, d5, cnt);
    }
    var card_image_picked : ((android.net.Uri) -> Unit)? = null;
    val pick_card_image = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if(uri != null) card_image_picked?.invoke(uri);
    }

    /** Paragraph start offsets covered by the selection [a, b]. */
    fun card_para_starts(e : CharSequence, a : Int, b : Int) : List<Int>
    {
        val res = ArrayList<Int>();
        var ps = a;
        while(ps > 0 && e[ps - 1] != '\n') ps--;
        val last = if(b > a) b - 1 else b;
        while(true)
        {
            res.add(ps);
            val nl = e.indexOf('\n', ps);
            if(nl < 0 || nl + 1 > last) break;
            ps = nl + 1;
        }
        return res;
    }
    fun card_selection(ed : EditText) : Pair<Int, Int>
    {
        val a = ed.selectionStart.coerceAtLeast(0);
        val b = ed.selectionEnd.coerceAtLeast(0);
        return Pair(minOf(a, b), maxOf(a, b));
    }
    fun card_has_list(e : Spanned, a : Int, b : Int) : Boolean
        = card_para_starts(e, a, b).any { card_list_kind(e, it) != 0 };
    fun card_strip_styles(e : Editable, a : Int, b : Int)
    {
        for(sp in e.getSpans(a, b, StyleSpan::class.java))
        {
            val st = e.getSpanStart(sp);
            val en = e.getSpanEnd(sp);
            val sty = sp.style;
            e.removeSpan(sp);
            if(st < a) e.setSpan(StyleSpan(sty), st, a, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            if(en > b) e.setSpan(StyleSpan(sty), b, en, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }
    fun card_toggle_style(ed : EditText, flag : Int)
    {
        val e = ed.text;
        val (a, b) = card_selection(ed);
        if(a == b)
        {
            Toast.makeText(this, "Select some text first.", Toast.LENGTH_SHORT).show();
            return;
        }
        if(card_has_list(e, a, b))
        {
            Toast.makeText(this, "Bold and italic aren't available inside lists.", Toast.LENGTH_SHORT).show();
            return;
        }
        val all = (a until b).all { e[it] == '\n' || e[it] == '\uFFFC' || (card_style_flags(e, it) and flag) != 0 };
        for(sp in e.getSpans(a, b, StyleSpan::class.java))
        {
            val st = e.getSpanStart(sp);
            val en = e.getSpanEnd(sp);
            val sty = sp.style;
            e.removeSpan(sp);
            if(st < a) e.setSpan(StyleSpan(sty), st, a, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            if(en > b) e.setSpan(StyleSpan(sty), b, en, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            val inner = if(all) (sty and flag.inv()) else sty;
            if(inner != 0) e.setSpan(StyleSpan(inner), maxOf(st, a), minOf(en, b), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if(!all) e.setSpan(StyleSpan(flag), a, b, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }
    fun card_toggle_list(ed : EditText, ordered : Boolean)
    {
        val e = ed.text;
        val (a, b) = card_selection(ed);
        val want = if(ordered) 2 else 1;
        val starts = card_para_starts(e, a, b);
        val margin = (30 * resources.displayMetrics.density).toInt();
        val all_same = starts.all { card_list_kind(e, it) == want };
        if(!all_same)
        {
            for(ps in starts)
            {
                val nl = e.indexOf('\n', ps);
                val pe = if(nl < 0) e.length else nl;
                if(e.substring(ps, pe).contains('\uFFFC'))
                {
                    Toast.makeText(this, "Take images and maths out of a line before making it a list.", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        }
        for(ps in starts)
        {
            val nl = e.indexOf('\n', ps);
            val pe = if(nl < 0) e.length else nl;
            for(sp in e.getSpans(0, e.length, card_list_span::class.java))
            {
                val st = e.getSpanStart(sp);
                val en = e.getSpanEnd(sp);
                if(st <= ps && en > ps)
                {
                    e.removeSpan(sp);
                    if(st < ps) e.setSpan(card_list_span(sp.ordered, sp.margin), st, ps, Spanned.SPAN_INCLUSIVE_INCLUSIVE);
                    if(en > pe + 1) e.setSpan(card_list_span(sp.ordered, sp.margin), pe + 1, en, Spanned.SPAN_INCLUSIVE_INCLUSIVE);
                }
            }
            if(!all_same)
            {
                card_strip_styles(e, ps, pe);
                e.setSpan(card_list_span(ordered, margin), ps, pe, Spanned.SPAN_INCLUSIVE_INCLUSIVE);
            }
        }
    }
    fun card_insert_marker(ed : EditText, span : Any) : Boolean
    {
        val e = ed.text;
        val (a, b) = card_selection(ed);
        if(card_has_list(e, a, b))
        {
            Toast.makeText(this, "Images and maths can't go inside a list.", Toast.LENGTH_SHORT).show();
            return false;
        }
        e.replace(a, b, "\uFFFC");
        e.setSpan(span, a, a + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ed.setSelection(a + 1);
        return true;
    }
    fun card_maths_dialog(ed : EditText)
    {
        val density = resources.displayMetrics.density;
        val box = LinearLayout(this);
        box.orientation = LinearLayout.VERTICAL;
        val pad = (20 * density).toInt();
        box.setPadding(pad, (8 * density).toInt(), pad, 0);

        val help = TextView(this);
        help.text = "Write the expression, using the buttons for templates. Put a value inside each pair of braces, like %over{ 1 }{ 2 }.";
        help.textSize = 13f;
        box.addView(help);

        val field = EditText(this);
        field.hint = "e.g. x = %over{ 1 }{ 2 }";
        field.minHeight = (56 * density).toInt();
        box.addView(field);

        val templates = listOf(
            "a/b" to "%over{  }{  }", "√" to "%sqrt{  }", "xⁿ" to "%pow{  }{  }", "xₙ" to "%subs{  }",
            "±" to "+-", "≤" to "%lte", "≥" to "%gte", "<" to "%lt", ">" to "%gt", "×" to "%cross",
            "σ" to "%lsigma", "ρ" to "%rho", "∈" to "%belongs", "ℝ" to "%real", "∪" to "%union", "∩" to "%intersect",
        );
        val scroller = HorizontalScrollView(this);
        val row = LinearLayout(this);
        row.orientation = LinearLayout.HORIZONTAL;
        for((label, text) in templates)
        {
            val btn = Button(this);
            btn.text = label;
            btn.setAllCaps(false);
            btn.minWidth = (52 * density).toInt();
            btn.setOnClickListener {
                val at = field.selectionStart.coerceAtLeast(0);
                field.text.insert(at, "$text ");
                field.requestFocus();
            }
            row.addView(btn);
        }
        scroller.addView(row);
        box.addView(scroller);

        val dlg = AlertDialog.Builder(this).setTitle("Insert maths").setView(box)
            .setPositiveButton("Insert", null).setNegativeButton("Cancel", null).show();
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val src = field.text.toString().trim();
            if(src.isEmpty())
            {
                field.error = "Type an expression first";
                return@setOnClickListener;
            }
            val data = try {
                val ops = flashcard_deck_maths.parse_maths_text(src);
                if(ops.isEmpty()) null else flashcard_maths_op.serialise(ops);
            } catch(e : Exception) {
                null;
            }
            if(data == null)
            {
                field.error = "That expression couldn't be read";
                return@setOnClickListener;
            }
            if(card_insert_marker(ed, card_maths_span(src, data)))
                dlg.dismiss();
        }
    }
    /** Shrinks a picked image and wraps it as an SVG resource (what the deck format stores images as). */
    fun card_prepare_image(uri : android.net.Uri, thumb_px : Int) : card_image_data?
    {
        val bounds = android.graphics.BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        contentResolver.openInputStream(uri)?.use { android.graphics.BitmapFactory.decodeStream(it, null, bounds) };
        if(bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
        var max_side = 1024;
        while(true)
        {
            val opts = android.graphics.BitmapFactory.Options();
            opts.inSampleSize = Integer.highestOneBit(maxOf(1, maxOf(bounds.outWidth, bounds.outHeight) / max_side));
            var bmp = contentResolver.openInputStream(uri)?.use { android.graphics.BitmapFactory.decodeStream(it, null, opts) } ?: return null;
            val big = maxOf(bmp.width, bmp.height);
            if(big > max_side)
            {
                val sc = max_side.toFloat() / big;
                bmp = android.graphics.Bitmap.createScaledBitmap(bmp, (bmp.width * sc).toInt().coerceAtLeast(1), (bmp.height * sc).toInt().coerceAtLeast(1), true);
            }
            val png = bmp.hasAlpha();
            val bos = java.io.ByteArrayOutputStream();
            bmp.compress(if(png) android.graphics.Bitmap.CompressFormat.PNG else android.graphics.Bitmap.CompressFormat.JPEG, 82, bos);
            val b64 = android.util.Base64.encodeToString(bos.toByteArray(), android.util.Base64.NO_WRAP);
            if(b64.length > 350000 && max_side > 256)
            {
                max_side = (max_side * 0.75).toInt();
                continue;
            }
            val w = bmp.width;
            val h = bmp.height;
            val mime = if(png) "image/png" else "image/jpeg";
            val svg = "<svg xmlns=\"http://www.w3.org/2000/svg\" xmlns:xlink=\"http://www.w3.org/1999/xlink\" width=\"$w\" height=\"$h\" viewBox=\"0 0 $w $h\"><image width=\"$w\" height=\"$h\" xlink:href=\"data:$mime;base64,$b64\"/></svg>";
            val ts = minOf(1f, thumb_px.toFloat() / maxOf(w, h));
            val thumb = android.graphics.Bitmap.createScaledBitmap(bmp, (w * ts).toInt().coerceAtLeast(1), (h * ts).toInt().coerceAtLeast(1), true);
            return card_image_data(svg, thumb);
        }
    }

    /** Deck creator: formatted questions and answers, saved in the same format as imported decks. */
    fun flashcards_create(fctx : flashcard_context)
    {
        setTitle("Create deck")
        val density = resources.displayMetrics.density
        val scroll = findViewById<ScrollView>(R.id.create_scroll)
        val name_field = findViewById<EditText>(R.id.deck_name_input)
        val card_list = findViewById<LinearLayout>(R.id.create_cards)
        val add_button = findViewById<Button>(R.id.add_card_button)
        val save_button = findViewById<Button>(R.id.save_deck_button)
        val cancel_button = findViewById<Button>(R.id.cancel_deck_button)
        val deck_resources = LinkedHashMap<String, String>()
        var focused : EditText? = null

        fun editor_of(row : View, question : Boolean) : EditText
            = row.findViewById<EditText>(if(question) R.id.card_question_input else R.id.card_answer_input)
        fun renumber()
        {
            for(i in 0 until card_list.childCount)
                card_list.getChildAt(i).findViewById<TextView>(R.id.card_number).text = "Card ${i + 1}"
        }
        fun add_row(focus : Boolean) : View
        {
            val row = layoutInflater.inflate(R.layout.item_create_card, card_list, false)
            for(question in listOf(true, false))
            {
                val ed = editor_of(row, question)
                ed.setOnFocusChangeListener { _, has -> if(has) focused = ed }
            }
            row.findViewById<View>(R.id.remove_card_button).setOnClickListener {
                if(card_list.childCount <= 1)
                {
                    editor_of(row, true).setText("")
                    editor_of(row, false).setText("")
                }
                else
                {
                    card_list.removeView(row)
                    renumber()
                }
            }
            card_list.addView(row)
            renumber()
            if(focus)
            {
                editor_of(row, true).requestFocus()
                scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
            }
            return row
        }
        fun leave()
        {
            set_ContentView(R.layout.activity_flashcards)
            flashcards_resume(fctx)
        }
        fun has_content() : Boolean
        {
            if(name_field.text.toString().isNotBlank()) return true
            for(i in 0 until card_list.childCount)
            {
                val row = card_list.getChildAt(i)
                if(editor_of(row, true).text.isNotBlank() || editor_of(row, false).text.isNotBlank()) return true
            }
            return false
        }
        fun target() : EditText?
        {
            val f = focused
            if(f == null || !f.isAttachedToWindow)
            {
                Toast.makeText(this, "Tap a question or answer first.", Toast.LENGTH_SHORT).show()
                return null
            }
            return f
        }

        add_row(false)
        add_button.setOnClickListener { add_row(true) }

        findViewById<Button>(R.id.fmt_bold).setOnClickListener { target()?.let { card_toggle_style(it, Typeface.BOLD) } }
        findViewById<Button>(R.id.fmt_italic).setOnClickListener { target()?.let { card_toggle_style(it, Typeface.ITALIC) } }
        findViewById<Button>(R.id.fmt_bullets).setOnClickListener { target()?.let { card_toggle_list(it, false) } }
        findViewById<Button>(R.id.fmt_numbers).setOnClickListener { target()?.let { card_toggle_list(it, true) } }
        findViewById<Button>(R.id.fmt_maths).setOnClickListener { target()?.let { card_maths_dialog(it) } }
        findViewById<Button>(R.id.fmt_image).setOnClickListener {
            val ed = target() ?: return@setOnClickListener
            card_image_picked = { uri ->
                lifecycleScope.launch {
                    val prepared = try {
                        withContext(Dispatchers.IO) { card_prepare_image(uri, (220 * density).toInt()) }
                    } catch(e : Exception) {
                        Log.e("deck", "Unable to read image", e)
                        null
                    }
                    if(prepared == null)
                    {
                        Toast.makeText(this@focus_main, "Couldn't read that image.", Toast.LENGTH_SHORT).show()
                        return@launch
                    }
                    if(!ed.isAttachedToWindow) return@launch
                    val used = deck_resources.values.sumOf { it.length }
                    if(used + prepared.svg.length > 1200000)
                    {
                        Toast.makeText(this@focus_main, "This deck has too many images. Remove one first.", Toast.LENGTH_LONG).show()
                        return@launch
                    }
                    var n = deck_resources.size + 1
                    while(deck_resources.containsKey("img$n")) n++
                    val id = "img$n"
                    val d = android.graphics.drawable.BitmapDrawable(resources, prepared.thumb)
                    d.setBounds(0, 0, prepared.thumb.width, prepared.thumb.height)
                    if(card_insert_marker(ed, card_image_span(d, id)))
                        deck_resources[id] = prepared.svg
                }
            }
            pick_card_image.launch("image/*")
        }

        cancel_button.setOnClickListener {
            if(!has_content())
            {
                leave()
                return@setOnClickListener
            }
            AlertDialog.Builder(this).setTitle("Discard this deck?")
                .setMessage("Anything you have typed will be lost.")
                .setPositiveButton("Discard") { _, _ -> leave() }
                .setNegativeButton("Keep editing", null).show()
        }

        save_button.setOnClickListener {
            val name = name_field.text.toString().trim()
            if(name.isEmpty())
            {
                name_field.error = "Give your deck a name"
                name_field.requestFocus()
                return@setOnClickListener
            }
            if(fctx.decks.any { it.deck_name.equals(name, true) })
            {
                name_field.error = "You already have a deck with this name"
                name_field.requestFocus()
                return@setOnClickListener
            }

            val cards = ArrayList<flashcard_entry>()
            val used_images = HashSet<String>()
            for(i in 0 until card_list.childCount)
            {
                val row = card_list.getChildAt(i)
                val qb = build_rich_text(editor_of(row, true).text)
                val ab = build_rich_text(editor_of(row, false).text)
                if(qb.text.isEmpty() && ab.text.isEmpty()) continue
                if(qb.text.isEmpty() || ab.text.isEmpty())
                {
                    Toast.makeText(this, "Card ${i + 1} needs both a question and an answer.", Toast.LENGTH_SHORT).show()
                    row.requestFocus()
                    scroll.post { scroll.requestChildFocus(row, row) }
                    return@setOnClickListener
                }
                used_images.addAll(qb.images)
                used_images.addAll(ab.images)
                cards.add(flashcard_entry(
                    qb.text, ab.text,
                    row.findViewById<CheckBox>(R.id.card_answer_centred).isChecked,
                    row.findViewById<CheckBox>(R.id.card_question_centred).isChecked,
                    0, flashcard_id(name, cards.size), -1, qb.spans, ab.spans
                ))
            }
            if(cards.isEmpty())
            {
                Toast.makeText(this, "Add at least one flashcard.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val resources_out = deck_resources.filterKeys { it in used_images }
            val deck = flashcard_deck(name, "", flashcard_list(cards.toList()), true, emptyList(), svg_resource_list(resources_out))

            // Same as importing a deck: add its cards to the daily stack.
            for(card in cards)
            {
                fctx.stacks.stacks[0].cards.add(card.id)
                fctx.todays.add(card)
            }
            update_stacks(fctx.stacks)
            cache_view?.insert_deck(deck)
            fctx.decks.add(deck)

            Toast.makeText(this, "Saved \"$name\" (${cards.size} cards)", Toast.LENGTH_SHORT).show()
            leave()
        }
    }
    fun flashcards_resume(fctx : flashcard_context)
    {
        runOnUiThread {
            initialise_menu_spinner("Flashcards", findViewById<AppCompatSpinner>(R.id.fmspinner));


            val import_button = findViewById<Button>(R.id.sbutton6);
            import_button.setOnClickListener {
                add_deck_lambda = { imported ->
                    // Same rule as FocusPY: a deck whose name is taken is added as "name (2)".
                    val it = deck_with_name(imported, unique_deck_name(imported.deck_name, fctx.decks.map { d -> d.deck_name }));
                    it.in_sdeck = true;
                    it.deck_cards.list.forEachIndexed { i, card ->
                        card.sdeck_id = 0;
                        card.done_last = -1;
                        fctx.stacks.stacks[0].cards.add(
                            card.id
                        );
                        fctx.todays.add(card);
                    }
                    update_stacks(fctx.stacks);

                    cache_view?.insert_deck(it);
                    fctx.decks.add(it);
                };
                import_flashcards.launch(arrayOf("*/*"));
            }

            val create_button = findViewById<Button>(R.id.sbutton7);
            create_button.setOnClickListener {
                set_ContentView(R.layout.activity_create_deck);
                flashcards_create(fctx);
            }

            val todays_btn = findViewById<Button>(R.id.button5);
            todays_btn.setOnClickListener {
                if(fctx.todays.size <= 0)
                {
                    Toast.makeText(this.applicationContext, "No more flashcards to do today.", Toast.LENGTH_SHORT).show();
                    return@setOnClickListener;
                }
                set_ContentView(R.layout.activity_flashcard_test);
                flashcard_test(fctx, null, fctx.todays.size.coerceAtMost(10), { stats, show_stats, delta ->
                    stats.sortByDescending { pair -> pair.first};
                    flashcard_test_publish(fctx, null, null, delta, stats);

                    set_ContentView(R.layout.activity_flashcards);
                    flashcards_resume(fctx);
                });
            }

            val stats_button = findViewById<Button>(R.id.button6);
            stats_button.setOnClickListener {
                set_ContentView(R.layout.activity_flashcard_statistics);
                do_flashcard_stats(fctx);
            }

            val test_button = findViewById<Button>(R.id.sbutton9);
            test_button.setOnClickListener {
                set_ContentView(R.layout.activity_list_decks);
                generic_flashcard_chooser(fctx, {
                    set_ContentView(R.layout.activity_flashcard_test);
                    val dick = fctx.decks[it];
                    val deck_c = dick.deck_cards.list;
                    flashcard_test(fctx, deck_c, deck_c.size.coerceAtMost(10), {stats, show_stats, delta ->
                        stats.sortByDescending { pair -> pair.first};
                        flashcard_test_publish(fctx, deck_c, dick, delta, stats);

                        set_ContentView(R.layout.activity_flashcards);
                        flashcards_resume(fctx);
                    });
                });
            }

            val daily_fc = findViewById<TextView>(R.id.textView23);
            daily_fc.text = fctx.stacks.stacks[0].cards.size.toString();
            val other_fc = findViewById<TextView>(R.id.textView25);
            other_fc.text = fctx.stacks.stacks[1].cards.size.toString();
            val weekly_fc = findViewById<TextView>(R.id.textView27);
            weekly_fc.text = fctx.stacks.stacks[2].cards.size.toString();

            val today_fc = findViewById<TextView>(R.id.fcnt);
            today_fc.text = "${fctx.todays.size} Flashcards remaining today";

            val list_button = findViewById<Button>(R.id.button7);
            list_button.setOnClickListener {
                set_ContentView(R.layout.activity_list_decks);
                flashcards_list(fctx);
            }

            val export_button = findViewById<Button>(R.id.sbutton8);
            export_button.setOnClickListener {
                set_ContentView(R.layout.activity_list_decks);
                generic_flashcard_chooser(fctx, {

                    set_ContentView(R.layout.activity_flashcards);
                    flashcards_resume(fctx);

                    val deck = fctx.decks[it];
                    export_deck_lambda = {
                        deck;
                    }
                    export_flashcards.launch(deck_file_slug(deck.deck_name) + ".xml");
                });
            }
        }
    }
    fun flashcards_loaded(decks_list: List<flashcard_deck>)
    {
        val decks = ArrayList(decks_list);
        val str = shared_prefs?.getString("flashcard_stacks", null);
        var stacks = flashcard_stacks(listOf(
            flashcard_stack(0, ArrayList()),
            flashcard_stack(1, ArrayList()),
            flashcard_stack(2, ArrayList()),
        ));
        if(str != null)
            stacks = Gson().fromJson(str, flashcard_stacks::class.java);

        val todays = ArrayList<flashcard_entry>();
        for(stack_id in stacks.stacks.indices)
        {
            val stack = stacks.stacks[stack_id];
            for(card in stack.cards)
            {
                val deck = decks_list.find { it.deck_name == card.deck_name } ?: continue;
                val deck_card = deck.deck_cards.list.getOrNull(card.card_entry) ?: continue;
                
                if(card_not_today(stack_id, deck_card.done_last)) todays.add(deck_card);
            }
        }

        val sts = shared_prefs?.getString("flashcard_stats", null);
        var stats = emptyList<flashcard_stats>();
        if(sts != null)
            stats = flashcard_converter().string_to_stats_list(sts);

        flashcards_resume(flashcard_context(decks, stacks, todays, ArrayList(stats)));
    }
    fun flashcards_update()
    {
        setTitle("Flashcards")
        cache_view?.all_flashcards?.hasActiveObservers()
        try {
            cache_view?.all_flashcards?.removeObserver(flash_observer);
        } catch (e: Exception) {
        }
        flash_sem.release();
        cache_view?.all_flashcards?.observe(this, flash_observer);
    }



    data class licence_ent(val name : String, val uri :String, val body : String, val deps : ArrayList<licenced_dep>);
    data class licenced_dep(val project : String, val devs : List<String>, val year : String)
    fun licences_update()
    {
        val exb = findViewById<Button>(R.id.dshare3);
        exb.setOnClickListener {
            set_ContentView(R.layout.activity_settings);
            settings_update();
        }

        lifecycleScope.launch {
            val licence_data = assets.open("licences.json");
            val extra_licences = assets.list("extra_licences");

            val bodies = ArrayList<Pair<String, String>>();
            if (extra_licences != null) {
                for(licence in extra_licences) {

                    Log.println(Log.DEBUG, "nempty", "opening $licence");
                    val jsont = assets.open("extra_licences/$licence");
                    val json = JSONObject(jsont.readBytes().toString(Charsets.UTF_8));

                    val body = json.getString("licence_body");
                    val key = json.getString("licence_key");

                    bodies.add(Pair(body, key));
                }
            } else Log.println(Log.DEBUG, "empty", "??");

            val str = licence_data.readBytes().toString(Charsets.UTF_8);

            val json = JSONObject(str);
            val licences = ArrayList<licence_ent>();

            val lcs = json.getJSONObject("license_texts");
            val deps = json.getJSONArray("dependencies");
            for(i in 0 until deps.length())
            {
                val entry = deps.getJSONObject(i);

                val name = entry.getString("project");
                var year = entry.getString("year");
                if(year == "null") year = "20xx"
                val devs = entry.getJSONArray("developers");
                val devl = ArrayList<String>();
                for(j in 0 until devs.length()) devl.add(devs.getString(j));

                val ld = licenced_dep(name, devl, year);

                val p_licences = entry.getJSONArray("licenses");
                for(j in 0 until p_licences.length())
                {
                    val licence_obj = p_licences.getJSONObject(j);
                    var uri = licence_obj.getString("license_url");
                    var licence = licence_obj.getString("license_key");
                    if(licence == "null") licence = licence_obj.getString("license");

                    val idx = licences.indexOfFirst {
                        it.name == licence;
                    }
                    if(idx < 0)
                        licences.add(licence_ent(licence, uri, lcs.optString(licence, bodies.firstOrNull {
                            it.second == licence
                        }?.first ?: ""), ArrayList(listOf(ld))));
                    else
                        licences[idx].deps.add(ld);
                }
            }

            runOnUiThread {
                val licence_view = findViewById<TextView>(R.id.textView33);
                val scv = findViewById<ScrollView>(R.id.scv_licences)
                licence_view.movementMethod = LinkMovementMethod.getInstance()

                var licence_indxs = Array(licences.size, {0});
                val strres = SpannableStringBuilder()
                strres.append("FocusFinder\nCopyright (C) 2026 mipusinit\nCopyright (C) 2026 Shorttuxgit\n\nModified by Shorttuxgit, 2026.\n\n")
                strres.append("This program is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version. It is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. The full license follows.\n\n")
                val gpl_start = strres.length
                strres.append(assets.open("gpl-3.0.txt").bufferedReader().use { it.readText() })
                strres.setSpan(RelativeSizeSpan(0.8f), gpl_start, strres.length, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
                strres.append("\n\nThird-party libraries\n\n")
                for(licence_idx in licences.indices)
                {
                    val licence = licences[licence_idx];
                    for(dep in licence.deps)
                    {
                        val len = strres.length;
                        strres.append(dep.project);
                        strres.setSpan(object : ClickableSpan() {
                            override fun onClick(widget: View) {
                                val layout = licence_view.layout ?: return
                                val line = layout.getLineForOffset(licence_indxs[licence_idx]);
                                val targetY = licence_view.top + layout.getLineTop(line)
                                scv.smoothScrollTo(0, targetY);
                            }
                        }, len, strres.length, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);

                        strres.append("\n");
                        strres.append(dep.devs.let { me ->
                            if(me.isNotEmpty()) me.joinToString("\n") { dev ->
                                "Copyright (c) ${dep.year} $dev"
                            } else "Copyright (c) ${dep.year} The original author or authors";
                        })

                        strres.append("\n\n");
                    }

                    licence_indxs[licence_idx] = strres.length;
                    strres.append("\n\n\n\n\n\n");
                    strres.append(licence.body);
                    strres.setSpan(RelativeSizeSpan(0.8f), licence_indxs[licence_idx], strres.length, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                    strres.append("\n\n\n\n\n\n");
                }

                licence_view.text = strres;
            }
        }
    }
    fun settings_update()
    {
        setTitle("Settings")
        val ldb = findViewById<Button>(R.id.share23);
        ldb.setOnClickListener {
            val fallback = {
                val options = ScanOptions();
                options.setCameraId(0);
                options.setDesiredBarcodeFormats(ScanOptions.QR_CODE);
                options.setPrompt("Scan a QR Code");
                options.setOrientationLocked(false);
                scan_qr.launch(options);
            }
            try
            {
                val options = GmsBarcodeScannerOptions.Builder()
                    .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                    .enableAutoZoom()
                    .build();

                val scanner = GmsBarcodeScanning.getClient(this, options)
                scanner.startScan().addOnSuccessListener { barcode ->
                    barcode.rawValue?.let { load_friend_week_data(it) };
                }.addOnFailureListener {
                    // no Google Play services: use the bundled scanner
                    fallback();
                }
            }catch(e : Exception) {
                fallback();
            }
        }

        val exb = findViewById<Button>(R.id.share3);
        exb.setOnClickListener {
            if(try_login)
            {
                try_login = false;
                do_login();
            }
            else {
                init_login_nt();
                ui_timetable_both();
            }
        }
        val sh4 = findViewById<Button>(R.id.share4);
        sh4.setOnClickListener {
            timetable_expect.set(0);
            cache_view?.clear_all();
            do_login();
        }
        val lcn = findViewById<Button>(R.id.nshare23);
        lcn.setOnClickListener {
            set_ContentView(R.layout.activity_licences);
            licences_update();
        }

        val fbox = findViewById<CheckBox>(R.id.checkBox2);
        fbox.isChecked = hide_friends;
        fbox.setOnClickListener {
            val isc = fbox.isChecked;
            with(shared_prefs?.edit()!!)
            {
                putBoolean("hide_friends", isc);
                apply();
            }
            hide_friends = isc;
        }

        val tbox = findViewById<CheckBox>(R.id.checkBox24h);
        tbox.isChecked = use_24h_time(this);
        tbox.setOnClickListener {
            set_24h_time(this, tbox.isChecked);
            update_widgets();
        }

        val abox = findViewById<CheckBox>(R.id.checkBoxAutoSignIn);
        abox.isChecked = auto_signin_enabled;
        abox.setOnClickListener {
            if(abox.isChecked)
            {
                // Turned on only after the agreement is accepted and the login is saved.
                abox.isChecked = false;
                show_autosignin_policy();
            }
            else
            {
                set_auto_signin(false);
                Toast.makeText(this, "Auto sign-in is off. Delete the saved login in your password manager if you want it removed.", Toast.LENGTH_LONG).show();
            }
        }

        val spnr = findViewById<Spinner>(R.id.spinner2);
        spnr.setSelection(0);
        val items : ArrayList<String> = ArrayList<String>(friends.size+1);
        for(i in 0 until friends.size+1)
        {
            if(i == friends.size)
                items.add("Delete a friends timetable data");
            else
                items.add("${friends[i].person_name}'s timetable");
        }
        var aa = ArrayAdapter<String>(this, R.layout.spinner_main_layout, items);
        aa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnr.adapter = aa;
        spnr.setSelection(items.size-1);

        spnr.post {
            spnr.onItemSelectedListener = object : OnItemSelectedListener {
                override fun onItemSelected(
                    p0: AdapterView<*>?,
                    p1: View?,
                    p2: Int,
                    p3: Long
                ) {
                    if(p2 == items.size-1)
                        return;

                    spnr.setSelection(items.size-1);

                    items.removeAt(p2);

                    aa.notifyDataSetChanged();

                    spnr.setSelection(items.size-1);
                    if(cur_selced >= p2)
                        try_login = true;
                    unloaded.set(false);
                    cache_view?.delete_of(friends[p2].person_name);
                    friends.removeAt(p2);
                }

                override fun onNothingSelected(p0: AdapterView<*>?) {

                }
            }
        }
    }
    fun initialise_menu_spinner(cur : String, itg : AppCompatSpinner, callback : (() -> Unit)? = null)
    {
        // Forecast, Transit and News have been removed from the main navigation.
        val items2 = arrayOf("Timetable", "Progress", "Flashcards")
        val i = items2.indexOf(cur).coerceAtLeast(0)
        val aa2 = ArrayAdapter<String>(this, R.layout.spinner_main_layout, items2)
        aa2.setDropDownViewResource(R.layout.spinner_layout)
        itg.adapter = aa2
        itg.setSelection(i)
        itg.post {
            itg.onItemSelectedListener = object : OnItemSelectedListener {
                override fun onItemSelected(
                    p0: AdapterView<*>?,
                    p1: View?,
                    p2: Int,
                    p3: Long
                ) {
                    if (p2 == i) return
                    when (items2[p2]) {
                        "Timetable" -> {
                            callback?.invoke()
                            init_login_nt()
                            ui_timetable_both()
                        }
                        "Progress" -> {
                            callback?.invoke()
                            set_ContentView(R.layout.activity_progress)
                            progress_update()
                        }
                        "Flashcards" -> {
                            callback?.invoke()
                            set_ContentView(R.layout.activity_flashcards)
                            flashcards_update()
                        }
                    }
                }

                override fun onNothingSelected(p0: AdapterView<*>?) { }
            }
            itg.setSelection(i)
        }
    }
    fun decrement_date(tview : TextView)
    {
        val wk = current_week_id();
        if (date.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY || wk != 0) {
            if(date.get(Calendar.DAY_OF_WEEK) == Calendar.MONDAY) {
                date.timeInMillis = week_starts[wk-1]!!.timeInMillis;
                date.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
            }
            else
                date.add(Calendar.DATE, -1);
            var dm = date.get(Calendar.DAY_OF_MONTH);
            var sdfmt = when (dm % 10) {
                1 -> sdfmt1;
                2 -> sdfmt2;
                3 -> sdfmt3;
                else -> {
                    sdfmt4; }
            }
            if (dm >= 11 && dm <= 13)
                sdfmt = sdfmt4;
            val s = sdfmt.format(date.getTime());
            tview.text = s;
            update_texts();
        }
    }
    fun end_week(tview: TextView)
    {
        if(date.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)
        {
            val wk = current_week_id();
            if(wk < 1)
                date.timeInMillis = week_starts[wk+1]!!.timeInMillis;
        }
        date.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
        var dm = date.get(Calendar.DAY_OF_MONTH);
        var sdfmt = when (dm % 10) {
            1 -> sdfmt1;
            2 -> sdfmt2;
            3 -> sdfmt3;
            else -> {
                sdfmt4; }
        }
        if (dm >= 11 && dm <= 13)
            sdfmt = sdfmt4;
        val s = sdfmt.format(date.getTime());
        tview.text = s;
        update_texts();
    }
    fun begin_week(tview: TextView)
    {
        if(date.get(Calendar.DAY_OF_WEEK) == Calendar.MONDAY)
        {
            val wk = current_week_id();
            if(wk > 0)
                date.timeInMillis = week_starts[wk-1]!!.timeInMillis;
        }
        date.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        var dm = date.get(Calendar.DAY_OF_MONTH);
        var sdfmt = when (dm % 10) {
            1 -> sdfmt1;
            2 -> sdfmt2;
            3 -> sdfmt3;
            else -> {
                sdfmt4; }
        }
        if (dm >= 11 && dm <= 13)
            sdfmt = sdfmt4;
        val s = sdfmt.format(date.getTime());
        tview.text = s;
        update_texts();
    }
    fun reset_day(tview : TextView)
    {
        val tst = create_gregorian();
        val wk = week_id_of(tst);
        date.timeInMillis = week_starts[wk]!!.timeInMillis;
        date.set(Calendar.DAY_OF_WEEK, tst.get(Calendar.DAY_OF_WEEK));
        var dm = date.get(Calendar.DAY_OF_MONTH);
        var sdfmt = when (dm % 10) {
            1 -> sdfmt1;
            2 -> sdfmt2;
            3 -> sdfmt3;
            else -> {
                sdfmt4; }
        }
        if (dm >= 11 && dm <= 13)
            sdfmt = sdfmt4;
        val s = sdfmt.format(date.getTime());
        tview.text = s;
        update_texts();
    }
    fun advance_date(tview : TextView)
    {
        val wk = current_week_id();
        if (date.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY || wk != 1) {
            if(date.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)
            {
                date.timeInMillis = week_starts[wk+1]!!.timeInMillis;
                date.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
            }
            else
                date.add(Calendar.DATE, 1);
            var dm = date.get(Calendar.DAY_OF_MONTH);
            var sdfmt = when (dm % 10) {
                1 -> sdfmt1;
                2 -> sdfmt2;
                3 -> sdfmt3;
                else -> {
                    sdfmt4; }
            }
            if (dm >= 11 && dm <= 13)
                sdfmt = sdfmt4;
            val s = sdfmt.format(date.getTime());
            tview.text = s;
            update_texts();
        }
    }
    fun ui_timetable_exits(b : Boolean = false)
    {
        runOnUiThread {
            var shareb = findViewById<Button>(R.id.share);
            var rref = findViewById<Button>(R.id.share2);
            val itg = findViewById<AppCompatSpinner>(R.id.spinner4);
            var spn = findViewById<Spinner>(R.id.spinner);
            spn.setSelection(cur_selced+1);

            initialise_menu_spinner("Timetable", itg);

            val items : Array<String> = Array<String>(friends.size+1, {
                if(it == 0)
                    "Your timetable";
                else
                    "${friends[it-1].person_name}'s timetable";
            });
            var aa = ArrayAdapter<String>(this, R.layout.spinner_person_item, items);
            spn.adapter = aa;
            spn.post {
                spn.onItemSelectedListener = object : OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, selc: View?, pos: Int, id: Long) {
                        if((pos-1) == cur_selced)
                            return;
                        if(pos == 0)
                            do_login();
                        else
                            load_friend_table(friends[pos-1]);
                        Log.println(Log.DEBUG, "tga", "pos: $pos");
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {
                        return;
                    }
                }
                spn.setSelection(cur_selced+1);
            }

            if(cur_selced < 0)
            {
                shareb.setCompoundDrawablesWithIntrinsicBounds(android.R.drawable.ic_menu_share, 0, 0, 0);
                shareb.setOnClickListener {
                    do_share_activity();
                }
            }
            else
            {
                shareb.setOnClickListener {
                    do_login();
                }
                shareb.setCompoundDrawablesWithIntrinsicBounds(android.R.drawable.ic_menu_close_clear_cancel, 0, 0, 0);
            }
            rref.setOnClickListener {
                set_ContentView(R.layout.activity_settings);
                settings_update();
            }
            if(!b)
                update_texts();
        }
    }
    fun ui_timetable_both()
    {
        runOnUiThread {
            ui_timetable();
            ui_timetable_exits(true);
        }
    }
    @SuppressLint("ClickableViewAccessibility")
    fun ui_timetable()
    {
        runOnUiThread {
            val tview = findViewById<TextView>(R.id.view7);
            val button2 = findViewById<Button>(R.id.button2);
            val button1 = findViewById<Button>(R.id.button);
            val button3 = findViewById<Button>(R.id.button3);
            var shareb = findViewById<Button>(R.id.share);

            var scv = findViewById<RecyclerView>(R.id.rv_timetable);

            var ly : LinearLayoutManager = LinearLayoutManager(this);
            scv.layoutManager = ly;
            scv.adapter = timetable_day_adapter(this);

            var lls = findViewById<View>(R.id.ll_timetable);
            var dm = date.get(Calendar.DAY_OF_MONTH);
            var rref = findViewById<Button>(R.id.share2);
            var spn = findViewById<Spinner>(R.id.spinner);
            val itg = findViewById<AppCompatSpinner>(R.id.spinner4);
            if(hide_friends)
                spn.visibility = View.GONE;
            else
                spn.visibility = View.VISIBLE;

            //initialise_menu_spinner("Timetable", itg);

            /*val items : Array<String> = Array<String>(friends.size+1, {
                if(it == 0)
                    "Your timetable";
                else
                    "${friends[it-1].person_name!!}'s timetable";
            });
            var aa = ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, items);
            spn.adapter = aa;
            spn.post {
                spn.onItemSelectedListener = object : OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, selc: View?, pos: Int, id: Long) {
                        if((pos-1) == cur_selced)
                            return;
                        if(pos == 0)
                            do_login();
                        else
                            load_friend_table(friends[pos-1]);
                        Log.println(Log.DEBUG, "tga", "pos: $pos");
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {
                        return;
                    }
                }
                spn.setSelection(cur_selced+1);
            }*/
            var sdfmt = when (dm % 10) {
                1 -> sdfmt1;
                2 -> sdfmt2;
                3 -> sdfmt3;
                else -> {
                    sdfmt4; }
            }
            if (dm >= 11 && dm <= 13)
                sdfmt = sdfmt4;
            val s = sdfmt.format(date.getTime());
            tview.text = s;
            /*if(cur_selced < 0)
            {
                shareb.setCompoundDrawablesWithIntrinsicBounds(android.R.drawable.ic_menu_share, 0, 0, 0);
                shareb.setOnClickListener {
                    do_share_activity();
                }
            }
            else
            {
                shareb.setOnClickListener {
                    do_login();
                }
                shareb.setCompoundDrawablesWithIntrinsicBounds(android.R.drawable.ic_menu_close_clear_cancel, 0, 0, 0);
            }
            rref.setOnClickListener {
                set_ContentView(R.layout.activity_settings);
                settings_update();
            }*/
            button2.setOnClickListener {
                decrement_date(tview);
            }
            button1.setOnClickListener {
                advance_date(tview);
            }
            button3.setOnClickListener {
                reset_day(tview);
            }
            scv.addOnItemTouchListener(object : rv_gesture_swipe(this) {
                override fun onClick(e: MotionEvent) {
                    if(e.x < scv.width/8)
                        decrement_date(tview);
                    else if(e.x > (scv.width*7) / 8)
                        advance_date(tview);
                }
                override fun onSwipeRight() {
                    decrement_date(tview);
                }

                override fun onDoubleClick(e : MotionEvent) {
                    if(e.x < scv.width/8)
                        return begin_week(tview);
                    else if(e.x > (scv.width*7)/8)
                        return end_week(tview);
                    else
                        return reset_day(tview);
                }

                override fun onSwipeLeft() {
                    advance_date(tview);
                }
            })
            lls.setOnTouchListener(object : gesture_swipe(this) {
                override fun onClick(e: MotionEvent) {
                    if(e.x < scv.width/8)
                        decrement_date(tview);
                    else if(e.x > (scv.width*7) / 8)
                        advance_date(tview);
                }
                override fun onSwipeRight() {
                    decrement_date(tview);
                }

                override fun onDoubleClick(e : MotionEvent) {
                    if(e.x < scv.width/8)
                        return begin_week(tview);
                    else if(e.x > (scv.width*7)/8)
                        return end_week(tview);
                    else
                        return reset_day(tview);
                }

                override fun onSwipeLeft() {
                    advance_date(tview);
                }
            });
            update_texts();
        }
    }
    fun set_week_time(d : Int, events : JSONArray)
    {
        for(i in 0 until events.length())
        {
            val ev = events.getJSONObject(i);
            var start_raw = ev.getString("start");
            var dt_week : GregorianCalendar = create_gregorian();
            var dt_start : GregorianCalendar = create_gregorian();
            var clean_start : String;
            try
            {
                clean_start = start_raw.split(".")[0].replace('T', ' ');

                dt_start.time = json_sdf.parse(clean_start)!!;

                dt_week.timeInMillis = (dt_start.timeInMillis/1000/60/60/24) * 24*60*60*1000;
                dt_week.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
            }
            catch(e : Exception)
            {
                continue;
            }
            week_starts[d] = dt_week;
            break;
        }
    }
    fun type_shortify(s : String, title : String) : String
    {
        return when(s)
        {
            "Study Period" -> "s";
            "exam" -> "e";
            else -> {
                when(title) {
                    "Personal Development" -> "s";
                    else -> "n";
                }
            };
        }
    }
    fun write_events(d_s : Int, events : JSONArray)
    {
        for(i in 0 until events.length())
        {
            var ev = events.getJSONObject(i);

            var start_raw = ev.getString("start");
            var end_raw = ev.getString("end");

            var clean_start : String;
            var clean_end : String;

            var dt_start : GregorianCalendar = create_gregorian();
            var dt_end : GregorianCalendar = create_gregorian();
            var dt_day : GregorianCalendar = create_gregorian();

            var day : Int;

            try
            {
                clean_start = start_raw.split(".")[0].replace('T', ' ');
                clean_end = end_raw.split(".")[0].replace('T', ' ');

                dt_start.time = json_sdf.parse(clean_start)!!;

                dt_end.time = json_sdf.parse(clean_end)!!;

                day = dt_start.get(Calendar.DAY_OF_WEEK) - 2;
                if(day < 0)
                    throw Exception();
                dt_day.timeInMillis = (dt_start.timeInMillis/1000/60/60/24) * 24*60*60*1000;
            }
            catch(e : Exception)
            {
                continue;
            }
            var title = ev.optString("title", "N/A");
            var room = ev.optString("room", "—");
            var staff = ev.optString("staff", "—");
            var type = ev.optString("type", "");

            if(room == "null")
                room = "—";

            if(staff == "null")
                staff = "—";

            if(type == "null")
                type = "";

            room = room.trim();
            if(room.length <= 0)
                room = "—";
            staff = staff.trim();
            if(staff.length <= 0)
                staff = "—";
            type = type.trim();
            if(type.length <= 0)
                type = "";

            type = type_shortify(type, title);

            val dta_start = create_gregorian();
            dta_start.time = timetable_day.desc_sdfmt.parse(timetable_day.desc_sdfmt.format(dt_start.getTime()))!!;

            val dta_end = create_gregorian();
            dta_end.time = timetable_day.desc_sdfmt.parse(timetable_day.desc_sdfmt.format(dt_end.getTime()))!!;

            Log.println(Log.DEBUG, "dbg", "got event $title, $room, $staff")
            days[day + d_s]?.add_ev(timetable_event(dta_start, dta_end, title, room, staff, type));
            days[day + d_s]?.set_day_id(dt_day);
        }
    }
    fun update_timetable(events: JSONArray, events_2 : JSONArray)
    {
        for(i in 0 until 2)
            week_starts[0] = create_gregorian();

        set_week_time(0, events);
        set_week_time(1, events_2);

        for(i in 0 until 12)
        {
            val week = i / 6;
            days[i] = timetable_day(nulltimetable_day!!, i, week_starts[week]!!);
        }
        var __date : GregorianCalendar = week_starts[0]!!;
        Log.println(Log.DEBUG, "dbg", "update_timetable with events");

        write_events(0, events);
        write_events(6, events_2);

        //timetable_widget_data.clear();
        //timetable_widget_data.addAll(days.filterNotNull());
        update_widgets();

        cur_selced = -1;
        cache_view?.clear_all();

        val udate = date;
        date = __date.clone() as GregorianCalendar;
        date.set(Calendar.DAY_OF_WEEK, udate.get(Calendar.DAY_OF_WEEK));

        val g : GregorianCalendar = create_gregorian();
        var wslist = ArrayList<String>();
        for(i in 0 until 2)
        {
            val ws = week_starts[i]!!;
            val zdt = ws.toZonedDateTime();
            val s = DateTimeFormatter.ISO_INSTANT.format(zdt);
            wslist.add(s);
        }
        var wlist : week_day_list = week_day_list(emptyList());
        for(i in 0 until 12)
        {
            val day = days[i];
            val wd : week_day = week_day(i, day?.describe()!!);
            wlist.day_list = wlist.day_list + wd;
        }

        var day = date.timeInMillis / 1000 / 60 / 60 / 24;
        var hour_m = g.get(Calendar.HOUR_OF_DAY);
        var minu = g.get(Calendar.MINUTE);

        //if(hour_m < 8 || (hour_m == 8 && minu <= 45))
        //    day--;
        var week_id = g.get(Calendar.WEEK_OF_YEAR);
        val calendar = Calendar.getInstance(Locale.getDefault())
        val firstDayInt = calendar.getFirstDayOfWeek()
        if(g.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY && firstDayInt == Calendar.SUNDAY)
            week_id--;
        var cache_save = week_cached(week_id, day, person_name!!, self_person, wlist, wslist.toList(), progresses);

        cache_view?.insert(cache_save);

        ui_timetable();
    }
    fun get_events(json_obj : JSONObject) : JSONArray?
    {
        var jlist_1 = json_obj.getJSONArray("components");
        for (i in 0 until jlist_1.length()) {
            var jo = jlist_1.getJSONObject(i);
            var v2 = jo.getJSONObject("effects");
            var v3 = v2.getJSONArray("dispatches");
            for (j in 0 until v3.length()) {
                var v4 = v3.getJSONObject((j));
                //Log.println(Log.DEBUG, "dbg3", "name: ${(v4.getJSONObject("name").getString())}");
                if (v4.getString("name") == "event-changed") {
                    var v5 = v4.getJSONObject("params");
                    var v6 = v5.getJSONArray("events");
                    return v6;
                }
            }
        }
        return null;
    }
    fun preload_timetable()
    {

    }
    fun load_timetable()
    {
        if(lbody == null)
            return;

        runOnUiThread{

            var url_target = "https://focus.barton.ac.uk";
            val s : String = CookieManager.getInstance().getCookie(url_target);
            val sa = s.split("; ");

            for(i in 0 until sa.size)
            {
                val str = sa[i];

                val arr_eq = str.split("=");
                val cn = arr_eq[0];
                val cv = arr_eq.stream().skip(1).collect(Collectors.joining("="));

                if(cn != "focus_session")
                    continue;

                val sc = "$cn=$cv; Max-Age=2592000; HttpOnly; Secure; SameSite=Lax";
                //Log.println(Log.DEBUG, "sc", "$sc");
                CookieManager.getInstance().setCookie(url_target, sc);
            }
            //Log.println(Log.DEBUG, "cookie", s);
            CookieManager.getInstance().flush();

            web_view!!.webViewClient = WebViewClient();
            val d = findViewById<ConstraintLayout>(R.id.main)
            d.removeView(web_view!!);
            web_view!!.clearHistory();
            web_view!!.clearCache(true);
            web_view!!.loadUrl("about:blank");
            web_view!!.onPause();
            //web_view!!.removeAllViews();
            //web_view!!.destroyDrawingCache();
            web_view!!.pauseTimers();
            //web_view!!.destroy();

            self_person = true;

            init_login();

            preload_timetable();

            try {
                val week1 = get_events(JSONObject(lbody!!))!!;
                val week2 = get_events(JSONObject(lbody_2!!))!!;

                update_timetable(week1, week2);
            } catch (e: Exception) {
                Log.println(Log.DEBUG, "dbge", e.toString());
            }

            ui_timetable_exits();
        }
    }
    fun init_nullt()
    {

        var c1 = GregorianCalendar(1970,0,1,8,45);
        var c2 = GregorianCalendar(1970,0,1,10,15);

        var c3 = GregorianCalendar(1970,0,1,10,30);
        var c4 = GregorianCalendar(1970,0,1,12,0);

        var c5 = GregorianCalendar(1970,0,1,12,45);
        var c6 = GregorianCalendar(1970,0,1,14,15);

        var c7 = GregorianCalendar(1970,0,1,14,30);
        var c8 = GregorianCalendar(1970,0,1,16,0);

        nulltimetable_day = timetable_day(6);
        nulltimetable_day?.add_ev(timetable_event(c1, c2, "Study Period", "—", "—", "s"));
        nulltimetable_day?.add_ev(timetable_event(c3, c4, "Study Period", "—", "—", "s"))
        nulltimetable_day?.add_ev(timetable_event(c5, c6, "Study Period", "—", "—", "s"))
        nulltimetable_day?.add_ev(timetable_event(c7, c8, "Study Period", "—", "—", "s"))
    }
    fun init_login_nt()
    {
        set_ContentView(R.layout.activity_focus_main);

        //Log.println(Log.DEBUG, "tagx", "${sdfmt1.format(date.time)}");

        //views[0] = timetable_view(findViewById<TextView>(R.id.v1time), findViewById<TextView>(R.id.v1room), findViewById<TextView>(R.id.v1staff), findViewById<TextView>(R.id.v1title), findViewById<LinearLayout>(R.id.l1), findViewById<RecyclerView>(R.id.rec1));
        //views[1] = timetable_view(findViewById<TextView>(R.id.v2time), findViewById<TextView>(R.id.v2room), findViewById<TextView>(R.id.v2staff), findViewById<TextView>(R.id.v2title), findViewById<LinearLayout>(R.id.l2), findViewById<RecyclerView>(R.id.rec2));
        //views[2] = timetable_view(findViewById<TextView>(R.id.v3time), findViewById<TextView>(R.id.v3room), findViewById<TextView>(R.id.v3staff), findViewById<TextView>(R.id.v3title), findViewById<LinearLayout>(R.id.l3), findViewById<RecyclerView>(R.id.rec3));
        //views[3] = timetable_view(findViewById<TextView>(R.id.v4time), findViewById<TextView>(R.id.v4room), findViewById<TextView>(R.id.v4staff), findViewById<TextView>(R.id.v4title), findViewById<LinearLayout>(R.id.l4), findViewById<RecyclerView>(R.id.rec4));
    }
    fun init_login()
    {
        init_login_nt();
        init_nullt();
    }
    fun get_double_grade(grade_id : Int, grade : String) : String
    {
        val mx = focus_progress_lesson.mdata[grade_id];
        val inv = !focus_progress_lesson.valid_grade(grade_id, grade);
        if(mx == -1 && inv)
            return grade;
        if(inv && !focus_progress_lesson.valid_grade(mx, grade))
            return grade;
        if(inv)
            return grade + grade;
        return grade;
    }
    fun validate_double_grade(grade_id : Int, grade : String) : String?
    {
        val mx = focus_progress_lesson.mdata[grade_id];
        val inv = !focus_progress_lesson.valid_grade(grade_id, grade);
        if(mx == -1 && inv)
            return null;
        if(inv && !focus_progress_lesson.valid_grade(mx, grade))
            return null;
        if(inv)
            return grade + grade;
        return grade;
    }
    fun validate_commit(commit : String) : String?
    {
        if(focus_progress_lesson.commit_grades.indexOf(commit) < 0)
            return null;
        return commit;
    }
    fun parse_progress(js : JSONArray) : ArrayList<focus_progress_lesson>
    {
        val arrl = ArrayList<focus_progress_lesson>();
        for(i in 0 until js.length())
        {
            val lesson = js.getJSONObject(i);
            val name = lesson.getString("lesson");

            val exams = lesson.getJSONArray("exams");
            val edates = lesson.getJSONArray("years");
            val grades = lesson.getJSONArray("grade");
            val ttgs = lesson.getJSONArray("ttg");
            val commits = lesson.getJSONArray("commit");

            val name_iv = name.split('-')[0].trim();
            val pr = intermd_data.find { it.first == name_iv }!!;
            val grade_max = pr.second;

            val grade_id = focus_progress_lesson.gid_from_max(grade_max);

            val ls = focus_progress_lesson(name, grade_id);
            for(j in 0 until exams.length())
            {
                val mx = focus_progress_lesson.mdata[grade_id];
                val grade_tbl = get_double_grade(grade_id, grades.getString(j));
                val ttg_tbl = get_double_grade(grade_id, ttgs.getString(j));
                var grade_valid = true;
                val grade : String = validate_double_grade(grade_id, grades.getString(j)) ?: ls.exams.getOrNull(ls.exams.size-1)?.grade.also { grade_valid = false; } ?: continue;
                var ttg_valid = true;
                val ttg : String = validate_double_grade(grade_id, ttgs.getString(j)) ?: ls.exams.getOrNull(ls.exams.size-1)?.ttg.also { ttg_valid = false; } ?: continue;
                val commit_tbl = commits.getString(j);
                var commit_valid = true;
                val commit = validate_commit(commit_tbl) ?: ls.exams.getOrNull(ls.exams.size-1)?.commit.also {  commit_valid = false; } ?: continue;

                if(!grade_valid && !commit_valid && !ttg_valid)
                    continue;

                ls.add_exam(
                    focus_progress_exam(
                        exams.getString(j),
                        edates.getString(j),
                        grade,
                        grade_tbl,
                        ttg,
                        ttg_tbl,
                        commit,
                        commit_tbl
                    )
                );
            }
            arrl.add(ls);
        }
        return arrl;
    }
    fun load_webview_up(username : String?, password : String?)
    {
        val acc = username != null && password != null;
        set_ContentView(R.layout.activity_focus_get)
        web_view = findViewById<WebView>(R.id.web);
        web_view!!.alpha = 1.0f;
        web_view!!.onResume();
        web_view!!.resumeTimers();

        web_view!!.settings.javaScriptEnabled = true;
        web_view!!.settings.domStorageEnabled = true;
        web_view!!.settings.allowFileAccess = false;
        web_view!!.settings.allowContentAccess = false;
        val ws = WebStorage.getInstance();
        ws.deleteAllData();

        var url_target = "https://focus.barton.ac.uk/saml/login";

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web_view!!, true);

        val fi = focus_inject(this);

        web_view!!.addJavascriptInterface(fi, "AndroidFocusInjection");

        web_view!!.webViewClient = object : WebViewClient()
        {
            override fun shouldOverrideUrlLoading(view : WebView?, request : android.webkit.WebResourceRequest?) : Boolean {
                // Only ever follow https links; block intent:, file:, content:, javascript: and plain http.
                val target = request?.url ?: return true;
                return target.scheme != "https";
            }
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                webview_trusted_origin = url_host_is(url, "focus.barton.ac.uk");
                if(url == null)
                    return;
                if(!webview_trusted_origin || !url.contains("timetable"))
                    return;

                Log.println(Log.DEBUG, "dbg2", "Got ON PAGE STARTED");
                view?.evaluateJavascript("(function() { const original_fetch = window.fetch; window.fetch = async (...args) => { const [url, options] = args; const response = await original_fetch(...args); if (options && options.method && options.method == 'POST' && url.includes(\"livewire\")) { try { const c = response.clone(); const url = c.url; const body = await c.text(); const jso = JSON.parse(options.body); const sdate = new Date(jso.components[0].calls[0].params[0].start); const edate = new Date(jso.components[0].calls[0].params[0].end); sdate.setDate(sdate.getDate() + 7); edate.setDate(edate.getDate() + 7); jso.components[0].calls[0].params[0].start = sdate.toISOString().split('.')[0] + \"Z\"; jso.components[0].calls[0].params[0].end = edate.toISOString().split('.')[0] + \"Z\"; options.body = JSON.stringify(jso); const ndate = await original_fetch(url, options); const body2 = await ndate.text(); window.localStorage.setItem(\"focus_inject_data_week_1\", body); window.localStorage.setItem(\"focus_inject_data_week_2\", body2); const wurl = window.location.href; window.location.href = wurl.substring(0, wurl.lastIndexOf('/')) + \"/progress\"; } catch (e) { throw e; } } return response; }; })();", null);
            }
            override fun onPageFinished(view : WebView?, url : String?)
            {
                super.onPageFinished(view, url);
                if(url == null)
                    return;
                if(acc)
                {
                    if(url == "https://focus.barton.ac.uk/login")
                    {
                        view?.evaluateJavascript(google_login_button_js(), null);
                        return;
                    }
                    else if(url_host_is(url, "accounts.google.com") && url.contains("accountchooser"))
                    {
                        view?.evaluateJavascript(google_account_chooser_js(username!!), null);
                        return;
                    }
                    else if(url_host_is(url, "accounts.google.com"))
                    {
                        // Credentials are only ever typed into Google's own sign-in host.
                        view?.evaluateJavascript(google_signin_js(username!!, password!!), null);
                        return;
                    }
                }
                // Everything below reads data from the Focus site, so never run it for any other host.
                if(!url_host_is(url, "focus.barton.ac.uk"))
                    return;
                if(!url.contains("home") || !url.contains("focus")) {
                    Log.println(Log.DEBUG, "url: ", "$url");
                    if(!url.contains("progress"))
                        return;
                    view?.evaluateJavascript("(function() { let return_val = \"\"; let return_val_2 = \"\"; const progress_data = []; try { return_val = localStorage.getItem(\"focus_inject_data_week_1\"); return_val_2 = localStorage.getItem(\"focus_inject_data_week_2\"); const s = document.querySelectorAll('table'); const hd = document.getElementsByClassName('text-xl font-semibold mb-1'); for (let i = 0; i < s.length; i++) { const sn = s[i]; const years = []; const exams = []; const grade = []; const ttg = []; const commit = []; const headers = sn.children[0]; const data = sn.children[1].children[0]; const yrs = headers.children[0]; const exms = headers.children[1]; let cyear = \"\"; let year_left = 1; let cyi = 1; for (let j = 1; j < data.childElementCount; j++) { if((--year_left) <= 0) { cyear = yrs.children[cyi].textContent.trim(); year_left = yrs.children[cyi++].colSpan; } years.push(cyear); exams.push(exms.children[j].textContent.trim()); grade.push(data.children[j].children[0].textContent.trim()); ttg.push(data.children[j].children[1].textContent.trim()); commit.push(data.children[j].children[2].textContent.trim()); } const hdr = hd[i].textContent.trim(); progress_data.push({ \"lesson\": hdr, \"years\": years, \"exams\": exams, \"grade\": grade, \"ttg\": ttg, \"commit\": commit, }); } } catch (e) { throw e; } return { 'week_1': return_val, 'week_2': return_val_2, 'progress': progress_data }; })();", object : ValueCallback<String?> {
                        override fun onReceiveValue(p0: String?) {
                            if(p0 == null)
                                return;
                            val us1 = JSONObject(p0);
                            val ustring = us1.getString("week_1");
                            val ustring2 = us1.getString("week_2");
                            val udata = parse_progress(us1.getJSONArray("progress"));
                            Log.println(Log.DEBUG, "msg", "udate: ${udata.joinToString {
                                it.lesson_name
                            }}");
                            //val ustring = JSONTokener(p0).nextValue() as String
                            fi.handle_post(url, ustring, ustring2, udata);
                        }
                    })
                    return;
                }


                var url_got = url;
                Log.println(Log.DEBUG, "dbg", url_got);
                var idx = url.indexOfLast {
                    it == '/'
                }
                if(idx < 0)
                    return;

                view?.evaluateJavascript("(function(){let return_val = \"\"; let return_val_2 = []; try { const welcome_string = document.getElementsByClassName(\"text-3xl font-bold\")[0].textContent.trim(); return_val = welcome_string; const prog = document.getElementsByClassName(\"bg-white py-2 pr-2 border-gray-400\"); for(let i = 0; i < prog.length; i++) { let lesson = prog[i].getElementsByClassName(\"text-sm font-semibold mt-2 mb-4 text-gray-700\")[0].textContent.trim(); let glist = prog[i].getElementsByClassName(\"bg-gray-100 gap-x-1 h-7 mb-1 flex flex-row grow flex-wrap justify-between\")[0]; let max_g = glist.children[glist.childElementCount-1].getElementsByClassName(\"text-sm\")[0].textContent.trim(); return_val_2.push({max_g, lesson}); } } catch(e) {} return {r1: return_val, r2: return_val_2} ;})();", object : ValueCallback<String?> {
                    override fun onReceiveValue(p0: String?) {
                        if(p0 == null)
                            return;
                        val us1 = JSONObject(p0);
                        val rs1 = us1.getString("r1");
                        val rs2 = us1.getJSONArray("r2");
                        for(i in 0 until rs2.length())
                        {
                            val obj = rs2.getJSONObject(i);
                            val lesson = obj.getString("lesson").split("-")[0].trim();
                            val mg = obj.getString("max_g");

                            intermd_data.add(Pair(lesson, mg));
                        }
                        fi.handle_user(rs1);
                    }
                });

                var url_timetable = url.subSequence(0, idx+1).toString() + "timetable";
                Log.println(Log.DEBUG, "dbg", url_timetable);

                view?.loadUrl(url_timetable);

                /*if(url != "https://focus.barton.ac.uk/login")
                {
                    var cookies_ = CookieManager.getInstance().getCookie(url);
                    if(cookies_ != null && cookies_.contains("session"))
                    {
                        cookies = cookies_;
                        webview.visibility = View.GONE;
                        Log.println(Log.DEBUG, "dbg", "page finished $url");
                        finish_login();
                    }
                }*/
            }
        }
        web_view!!.loadUrl(url_target);
    }
    fun load_webview()
    {
        // Default: nothing is read from or saved to the password manager; the user types on Google's page.
        if(!auto_signin_enabled)
        {
            load_webview_up(null, null);
            return;
        }
        fcrm.get_accounts {
            if(it != null)
                load_webview_up(it.data.getString("androidx.credentials.BUNDLE_KEY_ID"), it.data.getString("androidx.credentials.BUNDLE_KEY_PASSWORD"));
            else
                show_credential_setup(false);
        }
    }
    fun set_auto_signin(enabled : Boolean)
    {
        auto_signin_enabled = enabled;
        with(shared_prefs?.edit()!!)
        {
            putBoolean("auto_signin_enabled", enabled);
            apply();
        }
    }
    fun back_to_settings()
    {
        set_ContentView(R.layout.activity_settings);
        settings_update();
    }
    /** The agreement the user must accept before auto sign-in can be turned on. */
    fun show_autosignin_policy()
    {
        set_ContentView(R.layout.activity_autosignin_policy);
        val agree = findViewById<Button>(R.id.autosignin_agree_button);
        val decline = findViewById<Button>(R.id.autosignin_decline_button);
        val ack = findViewById<CheckBox>(R.id.autosignin_ack);
        agree.isEnabled = false;
        ack.setOnCheckedChangeListener { _, checked -> agree.isEnabled = checked; }
        decline.setOnClickListener { back_to_settings(); }
        agree.setOnClickListener {
            with(shared_prefs?.edit()!!)
            {
                putInt("auto_signin_policy_version", 1);
                putLong("auto_signin_policy_accepted_at", System.currentTimeMillis());
                apply();
            }
            show_credential_setup(true);
        }
    }
    /**
     * The login screen where the user types their email and password once so the password manager can save them.
     * from_settings = true when reached from Settings after accepting the agreement; auto sign-in is only
     * switched on once the password manager confirms it saved the login.
     */
    fun show_credential_setup(from_settings : Boolean)
    {
        set_ContentView(R.layout.activity_register_password);
        if(from_settings)
            back_callback?.isEnabled = true;
        val user = findViewById<EditText>(R.id.editTextTextEmailAddress);
        val pass = findViewById<EditText>(R.id.editTextTextPassword);
        val skip = findViewById<Button>(R.id.skip_button);
        val cont = findViewById<Button>(R.id.cont_button);
        if(from_settings)
        {
            skip.text = "Cancel";
            cont.text = "Save and turn on";
        }
        skip.setOnClickListener {
            if(from_settings)
                back_to_settings();
            else
                load_webview_up(null, null);
        }
        cont.setOnClickListener {
            val passw = pass.text.toString();
            val usern = user.text.toString().trim();

            if(usern.isEmpty()) {
                AlertDialog.Builder(this).setTitle("Invalid input")
                    .setMessage("Email length must be greater than 0")
                    .setPositiveButton(android.R.string.ok, null).show();
                return@setOnClickListener
            }
            if(!usern.endsWith("@barton.ac.uk", true))
            {
                AlertDialog.Builder(this).setTitle("Invalid input")
                    .setMessage("Email address must end with @barton.ac.uk domain")
                    .setPositiveButton(android.R.string.ok, null).show();
                return@setOnClickListener
            }
            if(passw.isEmpty()) {
                AlertDialog.Builder(this).setTitle("Invalid input")
                    .setMessage("Password length must be greater than 0")
                    .setPositiveButton(android.R.string.ok, null).show();
                return@setOnClickListener
            }
            val ptext = if(passw.length <= 2) passw else "${passw[0]}${"*".repeat(passw.length-2)}${passw[passw.length-1]}";
            AlertDialog.Builder(this).setTitle("Confirmation")
                .setMessage("Are you sure the email address ${usern} and password ${ptext} length ${passw.length} are correct?")
                .setPositiveButton(android.R.string.ok) { _, _ ->
                    if(from_settings)
                    {
                        fcrm.register_password(usern, passw) { saved ->
                            if(saved)
                            {
                                set_auto_signin(true);
                                Toast.makeText(this, "Auto sign-in is on.", Toast.LENGTH_LONG).show();
                            }
                            else
                                Toast.makeText(this, "Your password manager didn't save the login, so auto sign-in is still off.", Toast.LENGTH_LONG).show();
                            back_to_settings();
                        }
                    }
                    else
                    {
                        fcrm.register_password(usern, passw);
                        load_webview_up(usern, passw);
                    }
                }.setNegativeButton(android.R.string.cancel, null).show();
        }
    }
    fun cache_friend(friend: timetable_friend)
    {
        // A saved friend is a weekly template. Persist its display dates
        // relative to the current week, never the source share's old week.
        rebase_friend_weekly(friend);
        val cache_save = friend.serialise();

        unloaded.set(false);
        cache_view?.save_friend(cache_save);
    }
    /**
     * Re-anchor a shared weekly timetable to the current calendar week.
     * The share payload still contains its original two six-day blocks for
     * compatibility, but the timetable itself is the same every week. Keep
     * both display slots rolling forward without changing any lesson data.
     */
    fun rebase_friend_weekly(friend: timetable_friend)
    {
        if(friend.week_starts[0] == null) return;

        val now = create_gregorian();
        val localDate = java.time.LocalDate.of(
            now.get(Calendar.YEAR),
            now.get(Calendar.MONTH) + 1,
            now.get(Calendar.DAY_OF_MONTH)
        );
        val currentMonday = localDate.with(
            java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY)
        );

        val first = create_gregorian();
        first.set(currentMonday.year, currentMonday.monthValue - 1, currentMonday.dayOfMonth, 0, 0, 0);
        first.set(Calendar.MILLISECOND, 0);
        val second = first.clone() as GregorianCalendar;
        second.add(Calendar.DATE, 7);

        friend.week_starts[0] = first;
        friend.week_starts[1] = second;

        // Update date metadata only. The decoded lesson/event contents in all
        // 12 slots remain exactly as they were in the original share.
        for(i in 0 until 12)
        {
            val day = friend.days[i] ?: continue;
            val dayDate = (friend.week_starts[i / 6]!!.clone() as GregorianCalendar);
            dayDate.add(Calendar.DATE, i % 6);
            day.set_day_id(dayDate);
        }
    }

    fun load_friend_cache(week: week_cached) : timetable_friend
    {
        init_nullt();

        val name_p = week.name;
        val friend = timetable_friend(name_p, week.week_id, week.day_cached);

        for(i in 0 until 2)
        {
            val s = week.week_starts[i];
            val zdt = ZonedDateTime.parse(s, DateTimeFormatter.ISO_DATE_TIME);
            val og = create_gregorian();
            og.timeInMillis = GregorianCalendar.from(zdt).timeInMillis;
            friend.week_starts[i] = og;
        }

        for(i in 0 until 12)
        {
            val wid = i / 6;
            friend.days[i] = timetable_day(nulltimetable_day!!, i, friend.week_starts[wid]!!);
        }

        val len = min(week.week_days.day_list.size, 12);
        for(i in 0 until len)
        {
            val wid = i / 6;
            val week = week.week_days.day_list[i];


            friend.days[week.week_day]?.interpret(week.week_day_data);
            val di = create_gregorian();
            di.timeInMillis = friend.week_starts[wid]!!.timeInMillis;
            di.set(Calendar.DAY_OF_WEEK, (i%6) + Calendar.MONDAY);
            friend.days[week.week_day]?.set_day_id(di);
        }
        return friend;
    }
    fun load_friend_table(friend: timetable_friend)
    {
        // The college timetable repeats weekly. Roll its display dates forward
        // without changing the shared timetable data or share format.
        rebase_friend_weekly(friend);

        init_login();
        self_person = false;
        person_name = friend.person_name;

        /*val greg = create_gregorian();
        greg.timeInMillis = friend.day_time * 24 * 60 * 60 * 1000;

        greg.set(Calendar.DAY_OF_WEEK, date.get(Calendar.DAY_OF_WEEK));
        date = greg;*/

        for(i in 0 until 2)
        {
            week_starts[i] = friend.week_starts[i];
        }
        // Keep today's date. The rebased week_starts provide the current and
        // following week's display dates.
        date = create_gregorian();

        for(i in 0 until 12)
        {
            days[i] = friend.days[i];
        }
        cur_selced = friends.indexOf(friend);
        ui_timetable();
        ui_timetable_exits();
    }
    fun load_friend_week_data(data : String)
    {
        // Decompression and Base94 conversion are CPU-intensive. Keep them off
        // the UI thread so opening a share does not freeze the activity.
        init_login();
        lifecycleScope.launch {
            val raw = try {
                withContext(Dispatchers.Default) { decompress_94(data) }
            } catch(e : Exception) {
                Log.e("share", "Unable to decode timetable share", e);
                do_login();
                return@launch
            }
            load_friend_week_decoded(data, raw);
        }
    }

    private fun load_friend_week_decoded(data : String, raw_str : String)
    {
        try
        {
            val arr = raw_str.split("^");
            val vers = arr[0];
            val v = (base94.timetable_atlas[share_version]);
            if(v != vers[0]) {
                do_login();
                return;
            }
            // Older shares may carry a progress section after the timetable.
            // It is validated for compatibility but never imported.
            if(vers.length > 1 && base94.timetable_atlas[progress_version] != vers[1])
            {
                do_login();
                return;
            }
            val sday_ids = arr[1];
            val wstrs = sday_ids.split("~");

            for(i in 0 until wstrs.size) {
                val ba = base94.decode(wstrs[i], true);
                var day_id = 0L;

                for (j in 0 until ba.size) {
                    val b = ba[j].toUByte().toLong();
                    day_id = day_id or (b shl (j * 8));
                }
                val gc = create_gregorian();
                gc.timeInMillis = day_id*1000*60*60*24;

                week_starts[i] = gc;
            }

            //Log.println(Log.DEBUG, "day_id", "is $day_id bytes ${ba.size}");

            val name_fr = arr[2];

            val set = ArrayList<String>();
            val setl = arr[3].split('~');
            for(i in 0 until setl.size-1)
                set.add(setl[i]);

            val tset = ArrayList<String>();
            val tsetl = arr[4].split('~');
            for(i in 0 until tsetl.size-1)
                tset.add(tsetl[i]);

            val rset = ArrayList<String>();
            val rsetl = arr[5].split('~');
            for(i in 0 until rsetl.size-1)
                rset.add(rsetl[i]);

            self_person = false;
            person_name = name_fr;

            val greg = create_gregorian();
            greg.timeInMillis = week_starts[0]!!.timeInMillis;

            greg.set(Calendar.DAY_OF_WEEK, date.get(Calendar.DAY_OF_WEEK));

            date = greg;

            for(i in 0 until 12)
            {
                days[i] = timetable_day(nulltimetable_day!!, i);
            }

            for(i in 0 until 6)
            {
                val pday = if (i > 0) days[i-1] else null;
                val text_d = arr[i+6];
                days[i]!!.test_interpret_cmpr(text_d, pday, set.toTypedArray(), tset.toTypedArray(), rset.toTypedArray());
                val di = create_gregorian();
                di.timeInMillis = week_starts[0]!!.timeInMillis;
                di.set(Calendar.DAY_OF_WEEK, i+ Calendar.MONDAY);
                days[i]?.set_day_id(di);
            }

            for(i in 0 until 6)
            {
                val pday = days[i];
                val text_d = arr[i+12];
                days[i+6]!!.test_interpret_cmpr(text_d, pday, set.toTypedArray(), tset.toTypedArray(), rset.toTypedArray());
                val di = create_gregorian();
                di.timeInMillis = week_starts[1]!!.timeInMillis;
                di.set(Calendar.DAY_OF_WEEK, i + Calendar.MONDAY);
                days[i+6]?.set_day_id(di);
            }
            val calendar = Calendar.getInstance(Locale.getDefault())
            val firstDayInt = calendar.getFirstDayOfWeek()
            var week_id = greg.get(Calendar.WEEK_OF_YEAR);
            if(greg.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY && firstDayInt == Calendar.SUNDAY)
                week_id--;

            var day = greg.timeInMillis / 1000 / 60 / 60 / 24;
            var hour_m = greg.get(Calendar.HOUR_OF_DAY);
            var minu = greg.get(Calendar.MINUTE);

            //if(hour_m < 8 || (hour_m == 8 && minu <= 45))
            //    day--;

            val tf = timetable_friend(name_fr, week_id, day);
            for(i in 0 until 2)
                tf.week_starts[i] = week_starts[i];
            for(i in 0 until 12)
                tf.days[i] = days[i];
            cache_friend(tf);

            // Keep the in-memory friend list consistent with the database:
            // a new share from the same person updates their saved timetable.
            val existingFriend = friends.indexOfFirst {
                it.person_name.equals(tf.person_name, ignoreCase = true)
            }
            if (existingFriend >= 0) {
                friends[existingFriend] = tf;
                cur_selced = existingFriend;
            } else {
                friends.add(tf);
                cur_selced = friends.size - 1;
            }

            ui_timetable();
            ui_timetable_exits();
        }
        catch(e : Exception)
        {
            Log.println(Log.DEBUG, "err", "err: $e, ${e.printStackTrace()}");
            do_login();
            return;
        }
    }
    fun load_friend_week_msg(message : NdefMessage)
    {0
        val records = message.records ?: return;

        for(j in 0 until records.size)
        {
            val record = records[j];
            val mime_type = record.toMimeType()
            if(mime_type != "application/vnd.com.glorboflorbo.focusfinder.friend")
                continue;

            val data = record.payload ?: continue;

            //val raw_str = decompress_94(data.toString(Charsets.UTF_8));
            //Log.println(Log.DEBUG, "data", "reced ${data.toString(Charsets.UTF_8)} raw $raw_str");
            runOnUiThread {
                load_friend_week_data(data.toString(Charsets.UTF_8));
            }
        }
    }
    fun load_friend_week(intent : Intent)
    {
        val url = intent.data ?: return;
        lifecycleScope.launch {
            try {
                val data = withContext(Dispatchers.IO) {
                    contentResolver.openInputStream(url)?.use { stream -> stream.read_text_limited(1_000_000) }
                        ?: throw IllegalStateException("Unable to open shared timetable")
                }
                load_friend_week_data(data);
            } catch(e : Exception) {
                Log.e("share", "Unable to read timetable share", e);
                Toast.makeText(this@focus_main, "Unable to open this timetable share", Toast.LENGTH_LONG).show();
            }
        }
    }
    fun load_cache(week: week_cached?, is_main : Boolean) : Boolean
    {
        Log.println(Log.DEBUG, "tag", "week: $week");
        if(week == null)
            return false;
        if(!is_main)
        {
            val friend = load_friend_cache(week);
            friends.add(friend);
            return false;
        }
        return true;
    }
    fun do_login()
    {
        val calendar = Calendar.getInstance(Locale.getDefault())
        val firstDayInt = calendar.getFirstDayOfWeek()

        var gcur = create_gregorian();
        var week_id = gcur.get(Calendar.WEEK_OF_YEAR);
        if(gcur.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY && firstDayInt == Calendar.SUNDAY)
            week_id--;

        var week_day = gcur.get(Calendar.DAY_OF_YEAR);
        var hour_m = gcur.get(Calendar.HOUR_OF_DAY);
        var minu = gcur.get(Calendar.MINUTE);

        //if(hour_m < 8 || (hour_m == 8 && minu <= 45))
        //    week_day--;

        cur_selced = -1;
        Log.println(Log.DEBUG, "mm", "${Log.getStackTraceString(Throwable())}");
        var has_data = false;
        try {
            cache_view?.all_weeks?.removeObserver(cache_observer);
        }catch(e : Exception) {}
        unloaded.set(true);
        cache_view?.all_weeks?.observe(this, cache_observer);
        //Log.println(Log.DEBUG, "tagg", cache_view?.all_weeks?.value!!.joinToString());
        //if(has_data)
            return;


    }

    fun override_material_colours()
    {
        setTheme(R.style.Theme_FocusFinder_NoMaterial);
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent);
        Log.println(Log.DEBUG, "tgv2", "${intent.data}, ${intent.action}, ${intent.toString()}")
        if(intent.action == Intent.ACTION_VIEW)
        {
            load_friend_week(intent);
            return;
        }
        //else if(intent.action == NfcAdapter.ACTION_NDEF_DISCOVERED)
        //{
        //    load_friend_week_nfc(intent);
        //    return;
        //}
    }
    var current_layout : Int = 0;
    /** Auto sign-in is OFF until the user turns it on in Settings and accepts the agreement. */
    var auto_signin_enabled : Boolean = false;
    /** True only while the sign-in WebView is showing a page on https://focus.barton.ac.uk. */
    @Volatile var webview_trusted_origin : Boolean = false;
    var back_callback : OnBackPressedCallback? = null;
    /** Screens that have somewhere to go back to; the timetable has none, so back leaves the app there. */
    private val back_layouts = setOf(
        R.layout.activity_progress, R.layout.activity_flashcards, R.layout.activity_create_deck,
        R.layout.activity_list_decks, R.layout.activity_flashcard_test, R.layout.activity_flashcard_statistics,
        R.layout.activity_settings, R.layout.activity_licences, R.layout.activity_share,
        R.layout.activity_autosignin_policy,
    );
    fun set_ContentView(res : Int)
    {
        setContentView(res);
        current_layout = res;
        back_callback?.isEnabled = res in back_layouts;
    }
    /** Android back gesture / button: do what the on-screen exit button of the current screen does. */
    fun handle_back()
    {
        when(current_layout)
        {
            R.layout.activity_progress, R.layout.activity_flashcards -> {
                init_login_nt();
                ui_timetable_both();
            }
            R.layout.activity_create_deck -> findViewById<View>(R.id.cancel_deck_button)?.performClick();
            R.layout.activity_list_decks, R.layout.activity_flashcard_test, R.layout.activity_flashcard_statistics ->
                findViewById<View>(R.id.back_button)?.performClick();
            R.layout.activity_settings -> findViewById<View>(R.id.share3)?.performClick();
            R.layout.activity_licences -> findViewById<View>(R.id.dshare3)?.performClick();
            R.layout.activity_share -> findViewById<View>(R.id.shareexit)?.performClick();
            R.layout.activity_autosignin_policy -> findViewById<View>(R.id.autosignin_decline_button)?.performClick();
            R.layout.activity_register_password -> findViewById<View>(R.id.skip_button)?.performClick();
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        back_callback = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {
                handle_back();
            }
        }
        onBackPressedDispatcher.addCallback(this, back_callback!!);
        on_delete = {
            shared_prefs?.edit {
                remove("flashcard_stats");
                remove("flashcard_stacks");
            }
        }
        cache_view = ViewModelProvider(this)[week_view::class.java];
        shared_prefs = this.getPreferences(Context.MODE_PRIVATE);
        widget_prefs = this.getSharedPreferences("focusfinder_widget", Context.MODE_PRIVATE);
        nfc_adapter = NfcAdapter.getDefaultAdapter(this);
        //if(nfc_adapter != null)
        //{
        //    pending_intent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE);
        //}
        //Log.println(Log.DEBUG, "nfc", "nfc_adapter : $nfc_adapter");
        hce_supported = packageManager.hasSystemFeature(PackageManager.FEATURE_NFC_HOST_CARD_EMULATION);
        Log.println(Log.DEBUG, "nfcs", "nfc hce $hce_supported");
        enableEdgeToEdge()

        fcrm = focus_credential(MutableContextWrapper(this), this.application);

        hide_friends = shared_prefs?.getBoolean("hide_friends", false)!!;
        auto_signin_enabled = shared_prefs?.getBoolean("auto_signin_enabled", false)!!;

        alive_sem.drainPermits();
        alive_sem.tryAcquire();

        flash_sem.drainPermits();
        flash_sem.tryAcquire();

        cache_view?.all_flashcards?.observe(this, flash_observer);

        if(!DynamicColors.isDynamicColorAvailable())
            override_material_colours();
        else
            DynamicColors.applyToActivitiesIfAvailable(this.application);
        set_ContentView(R.layout.activity_focus_main)
        val vw = findViewById<ContentFrameLayout>(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(vw) { v, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()
                    or WindowInsetsCompat.Type.statusBars())
            v.updatePadding(
                left=insets.left,
                top=insets.top,
                right=insets.right,
                bottom=insets.bottom,
            )
            WindowInsetsCompat.CONSUMED
        }
        Log.println(Log.DEBUG, "tgv", "$intent, ${intent.action}")
        if(intent != null && intent.action == Intent.ACTION_VIEW)
        {
            load_friend_week(intent);
            return;
        }
        //if(intent != null && intent.action == NfcAdapter.ACTION_NDEF_DISCOVERED)
        //{
        //    load_friend_week_nfc(intent);
        //    return;
        //}

        do_login();
        /*
        days[0] = timetable_day(timetable_event(c1, c2, "Study Period", "-", "-"),
            timetable_event(c3, c4, "Computer Science - A Level", "N70", "-"),
            timetable_event(c5, c6, "Maths with Further Maths", "N52", "-"),
            timetable_event(c7, c8, "Study Period", "-", "-")
            );

        for(i in 1..5)
        {
            days[i] = days[0];
        }

        var tview = findViewById<TextView>(R.id.view7);
        var button2 = findViewById<Button>(R.id.button2);
        var button1 = findViewById<Button>(R.id.button);
        val s = sdfmt.format(date.getTime());
        tview.text = s;
        button2.setOnClickListener {
            date.add(Calendar.DATE, -1);
            val s = sdfmt.format(date.getTime());
            tview.text = s;
            update_texts();
        }
        button1.setOnClickListener {
            date.add(Calendar.DATE, 1);
            val s = sdfmt.format(date.getTime());
            tview.text = s;
            update_texts();
        }
        update_texts();*/
    }
}