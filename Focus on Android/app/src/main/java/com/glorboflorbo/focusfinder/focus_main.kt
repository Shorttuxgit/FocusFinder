/*

    Copyright (C) 2026 mipusinit

    This program is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version.

    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with this program.  If not, see <https://www.gnu.org/licenses/>.

*/

package com.glorboflorbo.focusfinder

import android.Manifest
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
import android.graphics.BitmapFactory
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
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.PictureDrawable
import android.location.Location
import android.location.LocationManager
import android.media.MediaMetadata
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.cardemulation.CardEmulation
import android.nfc.cardemulation.HostApduService
import android.nfc.tech.Ndef
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Looper
import android.os.Parcel
import android.os.ParcelFileDescriptor
import android.os.Parcelable
import android.provider.OpenableColumns
import android.text.Html
import android.text.Layout
import android.text.Layout.Alignment
import android.text.Spannable
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ImageSpan
import android.text.style.LeadingMarginSpan
import android.text.style.LineBackgroundSpan
import android.text.style.LineHeightSpan
import android.text.style.MetricAffectingSpan
import android.text.style.RelativeSizeSpan
import android.text.style.ReplacementSpan
import android.text.style.StyleSpan
import android.text.style.URLSpan
import android.util.Log
import android.util.TypedValue
import android.util.Xml
import android.view.GestureDetector
import android.view.Gravity
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebResourceRequest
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
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.SearchView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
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
import androidx.core.graphics.drawable.toDrawable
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
import androidx.room.concurrent.AtomicBoolean
import androidx.room.concurrent.AtomicInt
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.vectordrawable.graphics.drawable.VectorDrawableCompat
import com.caverock.androidsvg.SVG
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.color.DynamicColors
import com.google.android.material.tabs.TabLayout
import com.google.gson.Gson
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.integration.android.IntentIntegrator
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlSerializer
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InterruptedIOException
import java.io.ObjectOutputStream
import java.io.Serializable
import java.io.StringWriter
import java.lang.Integer.min
import java.math.BigInteger
import java.net.URL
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
import java.util.concurrent.TimeUnit
import java.util.stream.Collectors
import java.util.zip.Deflater
import java.util.zip.Inflater
import javax.net.ssl.HttpsURLConnection
import kotlin.concurrent.thread
import kotlin.math.abs
import kotlin.math.absoluteValue
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlin.time.DurationUnit
import kotlin.time.toDuration

val news_topics = mapOf(
    "Business" to "https://feeds.bbci.co.uk/news/business/rss.xml",
    "Cost of living" to "https://feeds.bbci.co.uk/news/topics/cljev4jz3pjt/rss.xml",
    "Culture" to "https://feeds.bbci.co.uk/news/entertainment_and_arts/rss.xml",
    "Film" to "https://feeds.bbci.co.uk/news/topics/cg41ylwvgjyt/rss.xml",
    "Gaming" to "https://feeds.bbci.co.uk/news/topics/c008ql15vdxt/rss.xml",
    "Music" to "https://feeds.bbci.co.uk/news/topics/cz4pr2gd872t/rss.xml",
    "Family & Education" to "https://feeds.bbci.co.uk/news/education/rss.xml",
    "Health" to "https://feeds.bbci.co.uk/news/health/rss.xml",
    "Politics" to "https://feeds.bbci.co.uk/news/politics/rss.xml",
    "Science & Environment" to "https://feeds.bbci.co.uk/news/science_and_environment/rss.xml",
    "Climate" to "https://feeds.bbci.co.uk/news/topics/cmj34zmwm1zt/rss.xml",
    "Technology" to "https://feeds.bbci.co.uk/news/technology/rss.xml",
    "Social media" to "https://feeds.bbci.co.uk/news/topics/c207p54m4pdt/rss.xml",
    "Disability" to "https://feeds.bbci.co.uk/news/disability/rss.xml",
);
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
class focus_news
{
    companion object {
        fun html_item_body(item: String, data: String, class_: String, id: String = ""): String {
            val proto = "<$item$id class=\"$class_\"";
            if (data.indexOf(proto) < 0)
                return "";
            val ist =
                data.substring(data.indexOf(proto) + 10 + item.length + class_.length + id.length);
            var di = 1;
            var off = 0;
            var ist_view = ist;
            while (di > 0) {
                val iy = ist_view.indexOf("<$item");
                val ix = ist_view.indexOf("</$item");
                if (iy < ix && iy >= 0) {
                    off += iy + 1 + item.length;
                    di++;
                } else if (ix >= 0) {
                    off += ix + 2 + item.length;
                    di--;
                } else {
                    return "";
                }
                ist_view = ist.substring(off);
            }
            return ist.substring(0, off - 2 - item.length);
        }
        data class split_arr(val id : String, val class_ : String);
        fun split_html_id(
            item: String,
            data: String,
            splits : List<split_arr>
        ): Array<Triple<String, Int, Int>>{
            val gilod = ArrayList<Triple<String, Int, Int>>();
            //val gil = ArrayList<Int>();

            for(vi in splits.indices) {
                val v = splits[vi];
                val ist = data.split("<$item ${v.id}");
                val si: Array<String> = ist.drop(1).toTypedArray();
                var isofar = ist[0].length + 2 + item.length + v.id.length;
                for (body in si) {
                    val body_norm = "<$item class=\"${v.class_}\"" + body;
                    val ab = html_item_body(item, body_norm, v.class_);
                    val adddot = Triple(ab, isofar, vi);
                    val comp = compareBy(Triple<String, Int, Int>::second);
                    val idx = gilod.binarySearch(adddot, comp);
                    if(idx < 0)
                        gilod.add(-(idx+1), adddot);
                    else
                        gilod.add(idx, adddot);
                    //gil.add(isofar);
                    isofar += body.length + 2 + item.length + v.id.length;
                }
            }
            return gilod.toTypedArray();
        }
        fun fetch_image(suri : String) : ByteArray {
            val uri = URL(suri);
            val data : ByteArray;
            with(uri.openConnection() as HttpsURLConnection)
            {
                setRequestProperty(
                    "User-Agent",
                    "Mozilla/5.0 (Android 17; Mobile; rv:160.0) Gecko/160.0 Firefox/160.0"
                );
                val _t = responseCode;
                Log.println(Log.DEBUG, "lg", "code $_t for $suri");
                data = getInputStream().readBytes();
            }
            return data;
        }
        fun fetch_html_body(suri: String): String {
            val uri = URL(suri);
            val data: String;
            with(uri.openConnection() as HttpsURLConnection)
            {
                setRequestProperty(
                    "User-Agent",
                    "Mozilla/5.0 (Android 17; Mobile; rv:160.0) Gecko/160.0 Firefox/160.0"
                );
                val _t = responseCode;
                Log.println(Log.DEBUG, "lg", "code $_t for $suri");
                val reader = getInputStream().bufferedReader();
                data = reader.readText();
            }
            return data;
        }
        fun article_summary(suri: String, images : ArrayList<String>, file : File): Pair<String, String> {
            val data: String = fetch_html_body(suri);

            val items = split_html_id(
                "div",
                data,
                listOf(
                    split_arr("data-block=\"text\" class=\"ssrcss-vxwoax-ComponentWrapper e1aon0op1\"",
                        "ssrcss-vxwoax-ComponentWrapper e1aon0op1"),
                    split_arr("data-block=\"image\" class=\"ssrcss-l7emlr-ComponentWrapper e1aon0op1\"",
                        "ssrcss-l7emlr-ComponentWrapper e1aon0op1"),
                    split_arr("data-block=\"subheadline\" class=\"ssrcss-vxwoax-ComponentWrapper e1aon0op1\"",
                        "ssrcss-vxwoax-ComponentWrapper e1aon0op1"),
                )
            )
            var sum = "";
            var body = "";
            //val iof = data.indexOf("ssrcss-94r6ik-Stack e1y4nx260");
            //val iof2 = data.indexOf("ssrcss-1pfbb52-TopicListHeaderWrapper etw6iwl0");
            items.forEachIndexed { index, item_pair ->
                val item = item_pair.first;
                when(item_pair.third)
                {
                    0 -> {
                        val bold = split_html_id(
                            "p",
                            item,
                            listOf(
                                split_arr("class=\"ssrcss-1q0x1qg-Paragraph e1jhz7w10\"",
                                    "ssrcss-1q0x1qg-Paragraph e1jhz7w10"),
                            )
                        )
                        bold.forEachIndexed { i, s1_pair ->
                            val s1 = s1_pair.first;
                            if(sum != "")
                            {
                                body += s1.drop(1).replace("<span class=\"visually-hidden ssrcss-i2z2ig-VisuallyHidden e16en2lz0\">, <!-- -->external</span>", "") + "<br><br>";
                                return@forEachIndexed;
                            }
                            val a1 = s1.split("<b>");
                            if (a1.size <= 1)
                                return@forEachIndexed;
                            sum = Html.fromHtml(s1.drop(1), Html.FROM_HTML_MODE_COMPACT).toString();
                        }
                    }
                    1 -> {
                        val captions = split_html_id(
                            "p",
                            item,
                            listOf(split_arr("class=\"ssrcss-1q0x1qg-Paragraph e1jhz7w10\"", "ssrcss-1q0x1qg-Paragraph e1jhz7w10"))
                        );
                        val img_html = Html.fromHtml(item.drop(1), Html.FROM_HTML_MODE_COMPACT);
                        val sp = SpannableString(img_html);
                        val img_spans = sp.getSpans(0, sp.length, ImageSpan::class.java)
                        if(img_spans.size <= 0)
                            return@forEachIndexed;
                        val image_span = img_spans[0];
                        if(!images.contains(image_span.source))
                        {
                            val src = image_span.source!!;
                            val data = fetch_image(src);
                            images.add(image_span.source!!);
                            val source = src.split("/").drop(3).joinToString("/");
                            val file = File(file, source);
                            Log.println(Log.DEBUG, "create", "${file}");
                            file.parentFile?.mkdirs();
                            file.createNewFile();
                            file.writeBytes(data);
                            Log.println(Log.DEBUG, "source", "data : ${data.size}, source $source");
                        }
                        val desc : String = if(captions.isNotEmpty())
                            "<p><i><small>${captions[0].first.drop(1)}</small></i></p>";
                        else
                            "";
                        val html = "<img src=\"${image_span.source}\">${desc}<br><br>";
                        body += html;
                    }
                    2 -> {
                        if(sum == "")
                            return@forEachIndexed;
                        body += "<h2>" + Html.fromHtml(item.drop(1), Html.FROM_HTML_MODE_COMPACT).toString() + "</h2>";
                    }
                }
            }

            if(items.isEmpty())
            {
                val mitems = split_html_id(
                    "div",
                    data,
                    listOf(
                        split_arr("data-block=\"text\" class=\"ssrcss-1sp09lk-ComponentWrapper e1aon0op1\"",
                            "ssrcss-1sp09lk-ComponentWrapper e1aon0op1"),
                        split_arr("data-block=\"image\" class=\"ssrcss-bcrzx2-ComponentWrapper e1aon0op1\"",
                            "ssrcss-bcrzx2-ComponentWrapper e1aon0op1"),
                    )
                );
                mitems.forEachIndexed { index, item_pair ->
                    val item = item_pair.first;
                    if(item_pair.third != 0)
                        return@forEachIndexed;
                    val bold = split_html_id(
                        "p",
                        item,
                        listOf(
                            split_arr("class=\"ssrcss-1q0x1qg-Paragraph e1jhz7w10\"",
                        "ssrcss-1q0x1qg-Paragraph e1jhz7w10"),

                        )
                    );
                    bold.forEachIndexed { i, s1_pair ->
                        val s1 = s1_pair.first;
                        if(sum != "")
                        {
                            body += s1.drop(1) + "<br><br>";
                            return@forEachIndexed;
                        }
                        val a1 = s1.split("<b>");
                        if (a1.size <= 1)
                            return@forEachIndexed;
                        sum = Html.fromHtml(s1.drop(1), Html.FROM_HTML_MODE_COMPACT).toString();
                    }
                }
            }
            /*val bold = split_html_id(
                "p",
                data,
                "class=\"ssrcss-1q0x1qg-Paragraph e1jhz7w10\" data-block=\"text\"",
                "ssrcss-1q0x1qg-Paragraph e1jhz7w10"
            );
            
            bold.first.forEachIndexed { i, s1 ->
                val i1 = bold.second[i];

                if(iof in 1..<i1 || iof2 in 1..i1) {
                    Log.println(Log.DEBUG, "fin", "this is off");
                    return@forEachIndexed;
                }

                if(i > 0 && i < (bold.second.size-1)) {
                    val ix = data.indexOf("<figcaption", bold.second[i-1]);
                    val iy = data.indexOf("</figcaption", i1);
                    if(ix < i1 && iy < bold.second[i+1] && ix >= 0 && iy >= 0) {
                        Log.println(Log.DEBUG, "exit", "inside figcaption => $s1 is ${ix}, ${iy}, ${bold.second[i+1]}, ${i1}");
                        return@forEachIndexed;
                    }
                }

                if(sum != "" && !s1.contains("This video can not be played"))
                {
                    body += s1.drop(1) + "<br><br>";
                    return@forEachIndexed;
                }
                val a1 = s1.split("<b>");
                if (a1.size <= 1)
                    return@forEachIndexed;
                sum = Html.fromHtml(s1.drop(1), Html.FROM_HTML_MODE_COMPACT).toString();
            }*/
            return Pair(body, sum);
        }
        fun topic_read_entry(parser : XmlPullParser, arr : ArrayList<news_article>, topic : String, today : Long, on_load : () -> Unit, images : ArrayList<String>, file : File)
        {
            parser.require(XmlPullParser.START_TAG, null, "item");
            var title = "";
            var uri = "";
            var desc = "";
            var pub_date = "";
            while(parser.next() != XmlPullParser.END_TAG)
            {
                if(parser.eventType != XmlPullParser.START_TAG)
                    continue;
                when(parser.name)
                {
                    "title" -> title = xml_read_tag(parser, "title");
                    "link" -> uri = xml_read_tag(parser, "link");
                    "description" -> desc = xml_read_tag(parser, "description");
                    "pubDate" -> pub_date = xml_read_tag(parser, "pubDate");
                    else -> xml_skip(parser);
                }
            }
            // so none of those fucking news "articles" which are actually just videos come through
            if(title != "" && uri != "" && uri.contains("articles"))
            {
                val body : String;
                val summary : String;
                article_summary(uri, images, file).let { r -> body = r.first; summary = r.second };
                on_load();
                arr.add(news_article(title, summary, uri, topic, today, pub_date, body));
            }
        }
        fun topic_articles(topic : String, cap : Int = Int.MAX_VALUE, on_load : () -> Unit, images : ArrayList<String>, file : File) : Array<news_article>
        {
            Log.println(Log.DEBUG, "news_topics", "topic $topic");
            val suri = news_topics[topic]!!;
            val data : String = fetch_html_body(suri);

            val greg = create_gregorian();
            var today = greg.timeInMillis/1000/60/60/24;
            if(greg.get(Calendar.HOUR_OF_DAY) < 7)
                today--;

            val is_ = data.byteInputStream()
            val news_array = ArrayList<news_article>();
            val _n = is_.use {
                is_ ->
                val parser = Xml.newPullParser();
                parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                parser.setInput(is_, null)
                parser.nextTag();

                parser.require(XmlPullParser.START_TAG, null, "rss");
                while(parser.next() != XmlPullParser.START_TAG);
                parser.require(XmlPullParser.START_TAG, null, "channel");
                while (parser.next() != XmlPullParser.END_TAG) {
                    if(parser.eventType != XmlPullParser.START_TAG)
                        continue;

                    if(parser.name == "item")
                        topic_read_entry(parser, news_array, topic, today, on_load, images, file);
                    else
                        xml_skip(parser);

                    if(news_array.size >= cap)
                        break;
                }
            }
            return news_array.toTypedArray();
        }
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
                    serialise_brtext(data, text.second.drop(skip_n), text_splits.getOrNull(index+1));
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
var visibile_busses = true;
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
            val r = if(restricted) timetable_atlas else ascii_atlas;
            var sz = BigInteger("${r.length}");
            var bi = BigInteger("0");
            for(i in str.length-1 downTo 0 )
            {
                bi *= sz;
                bi += BigInteger("${r.indexOf(str[i])}");
            }
            var ba = bi.toByteArray();
            return if(ba[0].toInt() == 0x0) ba.drop(1).toByteArray() else ba;
        }
    }
}
fun gregorians_today() : Long
{
    return create_gregorian().timeInMillis / 1000 / 60 / 60 / 24;
}
fun create_gregorian() : GregorianCalendar
{
    val gc = GregorianCalendar(Locale("en", "GB"));
    //gc.firstDayOfWeek = Calendar.MONDAY;
    return gc;
}
class timetable_event : Parcelable, Serializable
{
    constructor(parcel: Parcel)
    {
        time_start = parcel.readSerializable() as GregorianCalendar;
        time_end = parcel.readSerializable() as GregorianCalendar;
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
        day_id = parcel.readSerializable() as GregorianCalendar;
        for(i in 0 until 10)
            events[i] = parcel.readParcelable(timetable_event::class.java.classLoader);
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
        Log.println(Log.DEBUG, "Decoding", "${s}");
        var delta_ba : ByteArray = base94.decode(s.substring(0, 2), true);
        Log.println(Log.DEBUG, "delta_ba: ", "${delta_ba.size}, ${delta_ba[0]}");
        if(delta_ba.size == 1) delta_ba = byteArrayOf(0).plus(delta_ba);
        Log.println(Log.DEBUG, "delta_ba#2: ", "${delta_ba.size}, ${delta_ba[0]}");
        var delta = ByteBuffer.wrap(delta_ba).getShort().toInt();
        Log.println(Log.DEBUG, "delta", delta.toString());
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
                Log.println(Log.DEBUG, "ev ${kvi} list ${i}", ev);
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

                    time_start.time = ts_date;
                    time_end.time = te_date;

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

                    time_start.time = ts_date;
                    time_end.time = te_date;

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
                    time_start.time = ts_date;
                }
                else time_start = prev?.events[kvi]?.time_start?.clone() as GregorianCalendar;

                val time_end : GregorianCalendar;
                if((csc and 2) != 0)
                {
                    val ts = data[ki++];
                    var tss = base94.timetable_atlas.indexOf(ts[0]).toString() + ":" + base94.timetable_atlas.indexOf(ts[1]).toString();
                    var ts_date = (desc_sdfmt.parse(tss));
                    time_end = create_gregorian();
                    time_end.time = ts_date;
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

                Log.println(Log.DEBUG, "2 tss, tee", "${desc_sdfmt.format(ts_date)}, ${desc_sdfmt.format(te_date)}");

                var time_start = create_gregorian();
                var time_end = create_gregorian();

                time_start.time = ts_date;
                time_end.time = te_date;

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

                time_start.time = ts_date;
                time_end.time = te_date;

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
data class bus_stop_filter_list
(
    val bus_id : List<String>,
)

@Entity
data class bus_stop_ids
(
    @PrimaryKey val stop_id : String,
    @ColumnInfo val readable_name : String,
    @ColumnInfo val filter : bus_stop_filter_list,
)

@Entity
data class news_article
(
    @ColumnInfo val title : String,
    @ColumnInfo val summary : String,
    @ColumnInfo val uri : String,
    @ColumnInfo val topic : String,
    @ColumnInfo val day_cached: Long,
    @ColumnInfo val pub_date : String,
    @ColumnInfo val body : String,
)
{
    @PrimaryKey(autoGenerate = true) var article_id : Int = 0;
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

class bus_filter_list_converter
{
    @TypeConverter
    fun bus_filter_list_to_json(wlist : bus_stop_filter_list): String = Gson().toJson(wlist)
    @TypeConverter
    fun json_to_bus_filter_list(str : String): bus_stop_filter_list = Gson().fromJson(str,bus_stop_filter_list::class.java)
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
    @Query("SELECT * FROM bus_stop_ids")
    fun get_all_stops() : LiveData<List<bus_stop_ids>>;
    @Query("SELECT * FROM news_article")
    fun get_all_articles() : LiveData<List<news_article>>;
    @Query("SELECT * FROM week_cached WHERE week_id IN (:week_ids)")
    fun get_by_week(week_ids : IntArray) : List<week_cached>;
    @Query("SELECT * FROM flashcard_deck")
    fun get_all_flashcards() : LiveData<List<flashcard_deck>>;

    @Insert
    suspend fun insert_week(vararg week_days : week_cached);
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert_stop(vararg stops: bus_stop_ids);
    @Insert
    suspend fun insert_articles(vararg articles : news_article);
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert_decks(vararg decks : flashcard_deck);

    @Delete
    suspend fun delete_week(week_day : week_cached);
    @Query("DELETE FROM week_cached")
    suspend fun delete_all();
    @Query("DELETE FROM bus_stop_ids")
    suspend fun delete_all_stops();
    @Query("DELETE FROM news_article")
    suspend fun delete_all_articles();
    @Query("DELETE FROM week_cached WHERE name = :name AND is_main = 0")
    suspend fun delete_of(name : String);
    @Query("DELETE FROM bus_stop_ids WHERE stop_id = :id")
    suspend fun delete_stop(id : String);
    @Query("DELETE FROM flashcard_deck WHERE deck_name = :deck_name")
    suspend fun delete_deck(deck_name : String);
    @Query("UPDATE bus_stop_ids SET `filter` = :filter WHERE stop_id = :stop_id")
    suspend fun update_bus_filter(filter : bus_stop_filter_list, stop_id : String);
}
const val current_version = 29;
var delete_flashcard_prefs = false;
var on_delete : (() -> Unit)? = null;
data class db_chng(val version : Int, val wc_change : Boolean, val bsi_change : Boolean, val na_change : Boolean, val fd_change : Boolean)
{
    fun migration() : Migration
    {
        val m = object : Migration(version, version+1) {
            override fun migrate(db: SupportSQLiteDatabase) {
                if(wc_change) db.delete("week_cached", null, null);
                if(bsi_change) db.delete("bus_stop_ids", null, null);
                if(na_change) db.delete("news_article", null, null);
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
    db_chng(26, false, false, false, true).migration(),
    db_chng(27, false, false, false, true).migration(),
    db_chng(28, false, false, false, true).migration(),
)
@TypeConverters(value = [week_list_converter::class, bus_filter_list_converter::class, string_list_converter::class, progress_converters::class, flashcard_converter::class])
@Database(entities = [week_cached::class, bus_stop_ids::class, news_article::class, flashcard_deck::class], version = current_version, exportSchema = false)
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
                }).fallbackToDestructiveMigration().build();
                INSTANCE = instance;
                instance;
            }
        }
    }
}

class week_repo(private val dao : week_dao)
{
    val weeks = dao.get_all();
    val stops = dao.get_all_stops();
    val articles = dao.get_all_articles();
    val flashcards = dao.get_all_flashcards();
    suspend fun insert(todo: week_cached) = dao.insert_week(todo);
    suspend fun insert_stop(id : bus_stop_ids) = dao.insert_stop(id);
    suspend fun insert_article(art : news_article) = dao.insert_articles(art);
    suspend fun insert_deck(deck : flashcard_deck) = dao.insert_decks(deck);
    suspend fun delete_all() = dao.delete_all();
    suspend fun delete_all_stops() = dao.delete_all_stops();
    suspend fun delete_all_articles() = dao.delete_all_articles();
    suspend fun delete_week(week : week_cached) = dao.delete_week(week);
    suspend fun delete_of(name : String) = dao.delete_of(name);
    suspend fun delete_stop(id : String) = dao.delete_stop(id);
    suspend fun delete_deck(deck : String) = dao.delete_deck(deck);
    suspend fun update_bus_filter(new_filter : List<String>, id : String) = dao.update_bus_filter(
        bus_stop_filter_list
    (new_filter), id);
}

class week_view(application: Application) : AndroidViewModel(application)
{
    private val caches : week_repo;
    val all_weeks : LiveData<List<week_cached>>
    val all_stops : LiveData<List<bus_stop_ids>>;
    val all_articles : LiveData<List<news_article>>;
    val all_flashcards : LiveData<List<flashcard_deck>>;

    init
    {
        val dao = week_database.get_database(application).get_week_dao();
        caches = week_repo(dao);
        all_weeks = caches.weeks;
        all_stops = caches.stops;
        all_articles = caches.articles;
        all_flashcards = caches.flashcards;
    }

    fun insert(week : week_cached) = viewModelScope.launch {
        caches.insert(week);
    }
    fun insert_stop(stop : bus_stop_ids) = viewModelScope.launch {
        caches.insert_stop(stop);
    }
    fun insert_article(art : news_article) = viewModelScope.launch {
        caches.insert_article(art);
    }
    fun insert_deck(deck : flashcard_deck) = viewModelScope.launch {
        caches.insert_deck(deck);
    }
    fun clear_all() = viewModelScope.launch {
        caches.delete_all()
    }
    fun clear_all_stops() = viewModelScope.launch {
        caches.delete_all_stops();
    }
    fun clear_all_articles() = viewModelScope.launch {
        caches.delete_all_articles();
    }
    fun delete(week : week_cached) = viewModelScope.launch {
        caches.delete_week(week);
    }
    fun delete_of(name : String) = viewModelScope.launch {
        caches.delete_of(name);
    }
    fun delete_deck(deck : String) = viewModelScope.launch {
        caches.delete_deck(deck);
    }
    fun delete_stop(stop : String) = viewModelScope.launch {
        caches.delete_stop(stop);
    }
    fun update_bus_filter(new_filter : List<String>, id : String) = viewModelScope.launch {
        caches.update_bus_filter(new_filter, id);
    }
}
fun init_timerecycler(adapt : RecyclerView.Adapter<timetable_adapter.ViewHolder>, rec : RecyclerView)
{
    var ly : LinearLayoutManager = LinearLayoutManager(rec.context);
    rec.layoutManager = ly;
    val did = DividerItemDecoration(rec.context, ly.getOrientation());
    val drw = GradientDrawable();
    drw.setSize(1, 2);
    drw.setColor(rec.context.resources.getColor(R.color.separator));
    did.setDrawable(drw);
    rec.addItemDecoration(did);
    rec.adapter = adapt;
}
class transit_dep_adapter : RecyclerView.Adapter<transit_dep_adapter.ViewHolder>
{
    var infl : LayoutInflater;
    var ctx : Context;
    var stop : focus_main.bus_stop = focus_main.bus_stop("", emptyList(), emptyList(), emptyList(),
        ArrayList(), "");
    var flist = emptyList<focus_main.bus_stop_departure>();
    var list_s = emptyList<focus_main.bus_stop_departure>();
    constructor(c : Context)
    {
        ctx = c;
        infl = LayoutInflater.from(ctx);
    }

    fun set_stop(b : focus_main.bus_stop)
    {
        stop = b;
        list_s = stop.stop_deps.filter {
            stop.filter.indexOf(it.name) >= 0 || stop.filter.isEmpty();
        }
        flist = list_s.filter {
            it.name in special_busses
        };
        super.notifyDataSetChanged();
        //if(stop.stop_deps.size > 0)
        //    super.notifyItemRangeInserted(0, stop.stop_deps.size);
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val vw = infl.inflate(R.layout.transit_dep_data, parent, false);
        return ViewHolder(vw);
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val list = if(visibile_busses) list_s else flist;
        val item: focus_main.bus_stop_departure = list[position];
        if(item.name in special_busses)
            holder.hold.setBackgroundColor(get_colour_id(ctx, R.attr.p_material_primary_10));
        else
            holder.hold.setBackgroundColor(Color.TRANSPARENT);
        holder.bus.text = item.name;
        holder.desc.text = item.desc;
        val t = if(item.arrival == "Due") "Now" else item.arrival;
        holder.due.text = t;
    }

    override fun getItemCount(): Int {
        if(visibile_busses)
            return list_s.size;
        else
            return flist.size;
    }
    inner class ViewHolder : RecyclerView.ViewHolder {
        val bus : TextView;
        val desc : TextView;
        val due : TextView;
        val hold : LinearLayout;
        //val bs_d_adapt : timetable_adapter;

        constructor(iv : View) : super(iv) {
            bus = iv.findViewById<TextView>(R.id.bd_bus);
            desc = iv.findViewById<TextView>(R.id.bd_desc);
            due = iv.findViewById<TextView>(R.id.bd_due);
            hold = iv.findViewById<LinearLayout>(R.id.bd_view);
        }
    }

}
abstract class transit_onclick
{
    abstract fun onClickId(stop : focus_main.bus_stop, id : Int);
}
class transit_adapter(val onclick : transit_onclick, val view : week_view, val ctx : Context, val infl : LayoutInflater = LayoutInflater.from(ctx)) :
    RecyclerView.Adapter<transit_adapter.ViewHolder>()
{
    var list : ArrayList<focus_main.bus_stop> = ArrayList<focus_main.bus_stop>();
    var flist = ArrayList<focus_main.bus_stop>();
    /*fun clear_stops()
    {
        val l_ = list.size;
        val fl = flist.size;
        list.clear();
        flist.clear();

        if(fl <= 0 && (!visibile_busses || l_ <= 0))
            return;

        if(visibile_busses)
            super.notifyItemRangeRemoved(0, l_);
        else
            super.notifyItemRangeRemoved(0, fl);
    }*/

    fun change_stop(stop : focus_main.bus_stop, i : Int)
    {
        if(i >= list.size)
            return add_stop(stop);
        Log.println(Log.DEBUG, "update", "updating ${list[i].stop_name} with ${stop.stop_name} diff ${list[i].stop_deps.size} ${stop.stop_deps.size}");
        val ix = flist.indexOf(list[i]);
        val act = focus_main.bus_stop(stop.stop_name, stop.stop_busses, stop.stopf_busses, stop.stop_deps, list[i].filter, stop.stop_id);
        if(ix >= 0)
            flist[ix] = act;
        list[i] = act;

        if(visibile_busses)
            super.notifyItemChanged(i);
        else if(ix >= 0)
            super.notifyItemChanged(ix);
    }

    fun add_stop(stop : focus_main.bus_stop)
    {
        list.add(stop);
        if(stop.stopf_busses.size > 0)
        {
            flist.add(stop);
            super.notifyItemInserted(list.size-1);
        }
        else if(visibile_busses)
            super.notifyItemInserted(list.size-1);
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val vw = infl.inflate(R.layout.transit_data, parent, false);
        return ViewHolder(vw);
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val _list = if(visibile_busses) list else flist;
        val item: focus_main.bus_stop = _list[position];
        holder.tv.text = item.stop_name;
        holder.bs_b_adapt.t_list.clear();
        val __list = if(visibile_busses) item.stop_busses else item.stopf_busses;
        holder.bs_b_adapt.t_list.addAll(__list);
        holder.bs_b_adapt.filter_list = item.filter.clone() as ArrayList<String>;
        holder.bs_b_adapt.notifyDataSetChanged();

        holder.bs_d_adapt.set_stop(item);
        holder.idx = position;
        holder.mapb.setOnClickListener {
            onclick.onClickId(item, position);
        }
    }

    override fun getItemCount(): Int {
        return if(visibile_busses) list.size else flist.size;
    }
    abstract class transit_ontouch : RecyclerView.OnItemTouchListener
    {
        abstract val n : Int;
        abstract val cap : Int;
        override fun onInterceptTouchEvent(
            rv: RecyclerView,
            e: MotionEvent
        ): Boolean {
            if(n < cap)
                return false;
            val action = e.action;
            when (action) {
                MotionEvent.ACTION_MOVE -> rv.parent.requestDisallowInterceptTouchEvent(true);
            }
            return false;
        }

        override fun onTouchEvent(
            rv: RecyclerView,
            e: MotionEvent
        ) {
        }

        override fun onRequestDisallowInterceptTouchEvent(disallowIntercept: Boolean) {
        }
    }
    inner class ViewHolder : RecyclerView.ViewHolder {
        val tv : TextView;
        val bs_b : RecyclerView;
        val bs_b_adapt : timetable_adapter;

        val bs_d : RecyclerView;
        val bs_d_adapt : transit_dep_adapter;
        var idx : Int? = null;
        val mapb : Button;

        constructor(iv : View) : super(iv) {
            tv = iv.findViewById<TextView>(R.id.bs_name);
            bs_b = iv.findViewById<RecyclerView>(R.id.bs_busses);
            mapb = iv.findViewById<Button>(R.id.open_map);

            bs_b_adapt = object : timetable_adapter(false, ctx) {
                override fun on_item_click(item : Int) {
                    val i_dx = idx ?: return;
                    val _list = if(visibile_busses) list else flist;
                    val item_ = _list[i_dx];
                    val bus_n = t_list[item];
                    val fi = item_.filter.indexOf(bus_n);
                    if(fi >= 0)
                        item_.filter.remove(bus_n);
                    else
                        item_.filter.add(bus_n);
                    bs_d_adapt.set_stop(item_);
                    bs_b_adapt.filter_list = item_.filter.clone() as ArrayList<String>;
                    bs_b_adapt.notifyDataSetChanged();
                    view.update_bus_filter(item_.filter.toList(), item_.stop_id);
                    //list[item]
                }
            };

            bs_b.addOnItemTouchListener(object : transit_ontouch()
            {
                override val n: Int
                    get() = bs_b_adapt.t_list.size;
                override val cap : Int = 8;
            })
            init_timerecycler(bs_b_adapt, bs_b);

            bs_d = iv.findViewById<RecyclerView>(R.id.bs_deps);

            bs_d_adapt = transit_dep_adapter(ctx);

            bs_d.addOnItemTouchListener(object : transit_ontouch()
            {
                override val n: Int
                    get() = if(visibile_busses) bs_d_adapt.list_s.size else bs_d_adapt.flist.size;
                override val cap : Int = 5;
            })

            var ly : LinearLayoutManager = LinearLayoutManager(ctx);
            bs_d.layoutManager = ly;
            val did = DividerItemDecoration(ctx, ly.getOrientation());
            val drw = GradientDrawable();
            drw.setSize(1, 2);
            drw.setColor(ctx.resources.getColor(R.color.separator));
            did.setDrawable(drw);
            bs_d.addItemDecoration(did);
            bs_d.adapter = bs_d_adapt;
        }
    }
}
class article_adapter : RecyclerView.Adapter<article_adapter.ViewHolder>
{
    var infl : LayoutInflater;
    var ctx : Context;
    var list : List<news_article>;
    constructor(c : Context, v : List<news_article>)
    {
        ctx = c;
        infl = LayoutInflater.from(ctx);
        list = v;
    }

    fun change_topic(nv : List<news_article>)
    {
        list = nv;
        super.notifyDataSetChanged();
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val vw = infl.inflate(R.layout.article_layout, parent, false);
        return ViewHolder(vw);
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        holder.expanded = false;
        val art = list[position];
        holder.art_body.autoLinkMask = 0;
        holder.art_body.movementMethod = LinkMovementMethod.getInstance();
        val si = Html.fromHtml(art.body, Html.FROM_HTML_MODE_LEGACY, object : Html.ImageGetter {
            override fun getDrawable(source: String): Drawable? {
                val source_act = "images/" + source.split("/").drop(3).joinToString("/");
                val file = File(ctx.filesDir, source_act);
                Log.println(Log.DEBUG, "try decoding", "file ${file.toString()}, ${file.exists()}");
                if(!file.isFile || !file.exists())
                    return null;

                Log.println(Log.DEBUG, "decoding", "file ${file.toString()}");

                val bitmap = BitmapFactory.decodeFile(file.toString());

                val how = bitmap.height.toFloat() / bitmap.width.toFloat();
                val width = ctx.resources.displayMetrics.widthPixels;
                val height = width * how;
                Log.println(Log.DEBUG, "w", "${bitmap.width}, ${bitmap.height}, ${width}, ${height}");
                val drawable = bitmap.scale(width, height.roundToInt(), false).toDrawable(ctx.resources);

                Log.println(Log.DEBUG, "idth", "${width}")
                drawable.setBounds(0, 0, width, height.roundToInt());
                return drawable;
            }
        }, null);
        val sp = SpannableString(si);
        for(url_span in sp.getSpans(0, sp.length, URLSpan::class.java))
        {
            val uri = url_span.url
            if(!uri.startsWith("/"))
                continue;
            val new_uri = "https://www.bbc.co.uk" + uri;

            val st = si.getSpanStart(url_span);
            val en = si.getSpanEnd(url_span);
            sp.removeSpan(url_span);

            val uri_span = URLSpan(new_uri);
            sp.setSpan(uri_span, st, en, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        for(rel_span in sp.getSpans(0, sp.length, RelativeSizeSpan::class.java))
        {
            if(rel_span.sizeChange < 1)
                continue;
            val st = si.getSpanStart(rel_span);
            val en = si.getSpanEnd(rel_span);
            sp.removeSpan(rel_span);

            val r_span = RelativeSizeSpan(rel_span.sizeChange*1.5f);
            sp.setSpan(r_span, st, en, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        for(image_span in sp.getSpans(0, sp.length, ImageSpan::class.java))
        {
            Log.println(Log.DEBUG, "image_span: ", "${image_span.source}, ${image_span.drawable}, ${image_span.drawable.minimumWidth}, ${image_span.drawable.minimumHeight}");
        }
        holder.art_body.text = "";
        holder.art_body.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16f);
        holder.art_body.text = sp;

        holder.vsep.visibility = View.GONE;
        holder.art_body.visibility = View.GONE;
        holder.art_exp.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, android.R.drawable.arrow_down_float);

        holder.art_name.text = art.title;
        holder.art_date.text = "Published on ${art.pub_date}";
        holder.art_sum.text = art.summary;
        holder.art_uri.setOnClickListener {
            val browser_launch = Intent(Intent.ACTION_VIEW, art.uri.toUri());
            ctx.startActivity(browser_launch);
        }
        holder.art_exp.setOnClickListener {
            holder.expanded = !holder.expanded;
            if(holder.expanded)
            {
                holder.vsep.visibility = View.VISIBLE;
                holder.art_body.visibility = View.VISIBLE;
                holder.art_exp.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, android.R.drawable.arrow_up_float);
            }
            else
            {
                holder.vsep.visibility = View.GONE;
                holder.art_body.visibility = View.GONE;
                holder.art_exp.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, android.R.drawable.arrow_down_float);
            }
        }
    }

    override fun getItemCount(): Int {
        return list.size;
    }
    inner class ViewHolder : RecyclerView.ViewHolder {
        val art_name : TextView;
        val art_date : TextView;
        val art_sum : TextView;
        val art_uri : Button;
        val art_body : TextView;
        val vsep : View;
        val art_exp : Button;
        var expanded = false;
        //val bs_d_adapt : timetable_adapter;

        @SuppressLint("ClickableViewAccessibility")
        constructor(iv : View) : super(iv) {
            art_name = iv.findViewById<TextView>(R.id.art_name);
            art_date = iv.findViewById<TextView>(R.id.art_date);
            art_sum = iv.findViewById<TextView>(R.id.art_sum);
            art_uri = iv.findViewById<Button>(R.id.link_url);
            art_body = iv.findViewById<TextView>(R.id.art_body);
            vsep = iv.findViewById<View>(R.id.view48);
            art_exp = iv.findViewById<Button>(R.id.button4);
        }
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
    var sdfmt : SimpleDateFormat = SimpleDateFormat("HH:mm");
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
        val did = DividerItemDecoration(rec.context, ly.getOrientation());
        val drw = GradientDrawable();
        drw.setSize(1, 2);
        drw.setColor(rec.context.resources.getColor(R.color.separator));
        did.setDrawable(drw);
        rec.addItemDecoration(did);
        rec.adapter = adapt;
    }
    fun set_info(ev: timetable_event, s : ArrayList<String>, v : Boolean)
    {
        var str_b = sdfmt.format(ev.time_start.getTime());
        var str_a = sdfmt.format(ev.time_end.getTime());
        var str_c = "$str_b - $str_a";

        vtime.text = str_c;

        vroom.text = "room: ${ev.room}";
        vtitle.text = "${ev.title}";


        val cl = get_colour_id(rec.context, R.attr.p_material_primary_10);
        val cel = get_colour_id(rec.context, R.attr.p_material_tertiary_10);

        when(ev.type)
        {
            "s" -> {
                layout.setBackgroundColor(cl)
                vstaff.text = "type: free";
            };
            "e" -> {
                layout.setBackgroundColor(cel)
                vstaff.text = "type: exam";
            };
            else -> {
                layout.setBackgroundColor(Color.TRANSPARENT)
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
        Log.println(Log.DEBUG, "dbg", "got post from $url");
        focus_m.lbody = body;
        focus_m.lbody_2 = body_2;
        focus_m.progresses = data;
        focus_m.load_timetable();
    }
    @JavascriptInterface
    fun handle_user(user : String)
    {
        val ruser = user.replace('"', ' ');
        focus_m.person_name = ruser.trim().removePrefix("Welcome Back, ");
        Log.println(Log.DEBUG, "dbg", "got username ${focus_m.person_name} raw ${user} proc ${ruser}");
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
class weather_view(var visibility : TextView, var precipitation : TextView, var time : TextView, var icon : ImageView, var temp : TextView)
{
    var sdfmt = SimpleDateFormat("HH:mm");
    fun render(wh: weather_hour)
    {
        visibility.text = "${wh.visibility.toInt()} m";
        precipitation.text = String.format("%.2f mm", wh.rainp);
        time.text = sdfmt.format(wh.time.time);
        icon.setImageDrawable(wh.wdraw);
        temp.text = "${wh.temp}°C";
    }
}
class weather_hour
{
    var temp : Double;
    var rainp : Double;
    var wdraw : Drawable;
    var is_day : Boolean;
    var wcode : Int;
    var visibility : Double;
    var time : GregorianCalendar;
    constructor(t : Double, wb : Drawable, ranp : Double, is_dy : Boolean, wc : Int, v : Double, t2 : GregorianCalendar)
    {
        temp = t;
        wdraw = wb;
        rainp = ranp;
        is_day = is_dy;
        wcode = wc;
        visibility = v;
        time = t2;
    }
    fun is_raining() : Boolean
    {
        return (rainp > 0.01);
    }
}
class weather_day
{
    var min_temp : Double;
    var max_temp : Double;
    var wdraw : Drawable?;
    var rainp : Double;
    var is_day : Boolean;
    var today : Boolean;

    var time = arrayOfNulls<weather_hour>(16-8 + 1);
    constructor()
    {
        min_temp = 0.0;
        max_temp = 0.0;
        wdraw = null;
        rainp = 0.0;
        is_day = false;
        today = false;
    }

    fun initialise(td : Boolean, isd : Boolean, fc: focus_main)//mt : Double, mxt : Double, wb : Drawable, ranp : Double, is_dy : Boolean, t : Boolean)
    {
        //val wb = fc.weather_hours_to_draw(time);
        val (wb, mt, mxt, ranp) = fc.weather_hours_to_data(time);
        min_temp = mt;
        max_temp = mxt;
        wdraw = wb;
        rainp = ranp;
        if(td)
            is_day = isd;
        today = td;
    }
    fun add_wentry(wh : weather_hour, hour : Int)
    {
        if(hour < 8 || hour > 16)
            return;
        val nh = hour - 8;
        time[nh] = wh;
    }
    fun is_raining() : Boolean
    {
        return (rainp > 0.01);
    }
}
var current_share_name : String? = null;
var current_share : String? = null;
var current_nmsg : ByteArray? = null;
class focus_copy : ContentProvider()
{
    private val executor = Executors.newSingleThreadExecutor();
    var uri_matcher = UriMatcher(UriMatcher.NO_MATCH);
    override fun onCreate(): Boolean {
        uri_matcher.addURI("com.glorboflorbo.focusfinder", "*.fff", 0);
        uri_matcher.addURI("com.glorboflorbo.focusfinder", "thumb.png", 1);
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
                val c_current_share = current_share ?: return null;
                val pcd : Array<ParcelFileDescriptor> = ParcelFileDescriptor.createPipe();
                val read_pcd = pcd[0];
                val write_pcd = pcd[1];
                executor.execute {
                    ParcelFileDescriptor.AutoCloseOutputStream(write_pcd).use { stream ->
                        stream.write(c_current_share.toByteArray(Charsets.UTF_8));
                        stream.flush();
                    }
                }
                Log.println(Log.DEBUG, "matcas", "friend.fff $uri");
                return AssetFileDescriptor(read_pcd, 0, c_current_share.length.toLong());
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
                MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI -> row.add(MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI, "content://com.glorboflorbo.focusfinder/thumb.png".toUri());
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
    var progress = ArrayList<focus_progress_lesson>();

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

        return week_cached(this.week_id, this.day_time, this.person_name, false, wlist, wslist.toList(), this.progress);
    }
}
class transit_array_adapter(val ctx: Context, val layout: Int, val items : ArrayList<bus_stop_ids>, val items_string : ArrayList<String> =
    ArrayList<String>(items.map {
        bus -> bus.readable_name;
    }.toList())
) : ArrayAdapter<String>(ctx, layout, items_string) {

    fun update_items(new_items : ArrayList<bus_stop_ids>)
    {
        items.clear();
        items.addAll(new_items);

        items_string.clear();
        items_string.addAll(new_items.map {
            bus -> bus.readable_name
        });

        super.notifyDataSetChanged();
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
    fun register_password(username : String, password : String) = viewModelScope.launch {
        val pass_request = CreatePasswordRequest(id = username, password = password);
        coroutineScope {
            try {
                val res = crm.createCredential(ctx, pass_request)
                Log.println(Log.DEBUG, "res", res.data.keySet().joinToString());
            } catch (e: CreateCredentialException) {
                Log.println(Log.DEBUG, "eg", "${e.printStackTrace()}");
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
    var cookies: String? = null;
    var sdfmt4: SimpleDateFormat = SimpleDateFormat("EEEE, d'th' MMMM yyyy");
    var sdfmt3: SimpleDateFormat = SimpleDateFormat("EEEE, d'rd' MMMM yyyy");
    var sdfmt2: SimpleDateFormat = SimpleDateFormat("EEEE, d'nd' MMMM yyyy");
    var sdfmt1: SimpleDateFormat = SimpleDateFormat("EEEE, d'st' MMMM yyyy");
    var json_sdf: SimpleDateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    var fc_sdf = SimpleDateFormat("dd/MM/yy");
    var week_starts = arrayOfNulls<GregorianCalendar>(2);
    var days = arrayOfNulls<timetable_day>(12);
    var wdays = arrayOfNulls<weather_day>(14);
    //var views = arrayOfNulls<timetable_view>(4);
    var wviews = arrayOfNulls<weather_view>(9);
    var lbody: String? = null;
    var lbody_2 : String? = null;
    var progresses = ArrayList<focus_progress_lesson>();
    var intermd_data = ArrayList<Pair<String, String>>();
    var web_view: WebView? = null;
    var person_name: String? = null;
    var self_person: Boolean = false;
    var nulltimetable_day: timetable_day? = null;
    var weather_cached = AtomicBoolean(false);
    var cache_view: week_view? = null;
    var fusedLocationClient: FusedLocationProviderClient? = null;
    var longt: Double = 0.0;
    var latt: Double = 0.0;
    var friends = ArrayList<timetable_friend>();
    var cur_selced = -1;
    var unloaded: AtomicBoolean = AtomicBoolean(true);
    var bus_stopped = Semaphore(-1);
    var bus_data = Semaphore(-1);
    var news_sem = Semaphore(-1);
    var flash_sem = Semaphore(-1);
    var nclear_ui = AtomicBoolean(false);
    var current_lesson = 0;

    // bus_stopped : AtomicBoolean = AtomicBoolean(false);
    var shared_prefs: SharedPreferences? = null;
    var widget_prefs : SharedPreferences? = null;
    var weather: Boolean = true;
    var cur_weather : Boolean = true;
    var hide_friends: Boolean = false;
    var weather_locale = false;
    var share_progress = false;
    var cur_weather_locale = false;
    var dweather_hash = Hashtable<Int, Drawable>();
    var current_temp: Double = 0.0;
    var mod_count: AtomicInt = AtomicInt(0);
    //var nmod_count : AtomicInt = AtomicInt(0);
    val alive_sem = Semaphore(-1);
    var transit_refresh = 30;
    var nfc_adapter: NfcAdapter? = null;
    val share_version = 4;
    val progress_version = 1;
    var try_login = false;
    var news_expect : AtomicInt = AtomicInt(0);
    var timetable_expect : AtomicInt = AtomicInt(-1);
    var export_deck_lambda : (() -> flashcard_deck)? = null;
    val export_flashcards = registerForActivityResult(ActivityResultContracts.CreateDocument("application/xml"), {
        Log.println(Log.DEBUG, "result", "$it");
        if(it == null) return@registerForActivityResult;
        Log.println(Log.DEBUG, "it", it.toString());

        val deck = export_deck_lambda?.invoke() ?: return@registerForActivityResult;

        val xml = flashcard_deck_xml.serialise_deck(deck);
        val oos = contentResolver.openOutputStream(it);
        oos?.write(xml.toByteArray());
        oos?.close()
    })
    var add_deck_lambda : ((flashcard_deck) -> Unit)? = null;
    val import_flashcards = registerForActivityResult(ActivityResultContracts.OpenDocument()) {
        Log.println(Log.DEBUG, "result", "$it");
        if(it == null) return@registerForActivityResult;

        Log.println(Log.DEBUG, "it", it.toString());

        val ois = contentResolver.openInputStream(it);
        val data = ois!!.bufferedReader().readText();
        ois.close();

        val res = flashcard_deck_xml.parse_flashcard_deck(data);
        Log.println(Log.DEBUG, "res", "res : ${res.deck_name}");

        add_deck_lambda?.invoke(res);

        for(card in res.deck_cards.list)
        {
            Log.println(Log.DEBUG, "res", "question => \n${card.question}");
            Log.println(Log.DEBUG, "res", "answer => \n${card.answer}");
        }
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
    val article_observer : Observer<List<news_article>> = Observer { articles ->
        val v = news_expect.get();
        if(v > 0 && v != articles.size)
            return@Observer;
        //if(nmod_count.updateAndGet { i -> if(i>0)i-1 else i; } > 0)
        //    return@Observer;
        if(!news_sem.tryAcquire())
            return@Observer;

        val greg = create_gregorian();
        var today = greg.timeInMillis/1000/60/60/24;
        if(greg.get(Calendar.HOUR_OF_DAY) < 7)
            today--;
        val bool = articles.any { it.day_cached == today };
        if(!bool)
            news_thread();
        else
            news_load(articles);
    }
    val stop_observer: Observer<List<bus_stop_ids>> = Observer { cur_view ->
        val stop_ac = acquire_stop();
        if (stop_ac == 0)
            return@Observer
        if (stop_ac == 1) {
            if (mod_count.getAndUpdate { i ->
                    if (i > 0) i - 1 else i;
                } > 0)
                bus_data.release();
            else
                transit_do_thread(cur_view);
        } else if (stop_ac == 2) {
            runOnUiThread {
                transit_update_list(cur_view);
            }
        }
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

            val cli = nclear_ui.getAndSet(false);
            var tc: week_cached? = null;
            var t: Boolean =
                week_caches.filter { it.week_id == week_id }.map {
                    if (load_cache(it, it.is_main)) {
                        tc = it; true; } else false;
                }
                    .any { it };
            if (!t)
                load_webview();
            else if (tc != null) {
                if(cli)
                    init_nullt()
                else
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

                if(!cli) {
                    ui_timetable();
                    load_weather(::ui_timetable_exits);
                }
                else
                    progress_update_done();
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

    fun acquire_stop(): Int {
        if (!bus_stopped.tryAcquire()) {
            if (!bus_data.tryAcquire())
                return 0;
            return 1;
        }
        return 2;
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
    fun update_texts() {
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
        update_weather_day();
    }

    fun update_weather_day() {
        val wk = current_week_id();
        var d = date.get(Calendar.DAY_OF_WEEK) - 2;
        if (d < 0)
            d = 6;
        var weekd = wdays[d + wk*7];
        if (weekd == null || !weather) {
            var iview = findViewById<ImageView>(R.id.imageView);
            iview.visibility = View.GONE;
            var weahter = findViewById<TextView>(R.id.weahter);
            weahter.visibility = View.GONE;
            return;
        }
        //if(weekd.is_raining() || !weekd.is_day)
        //    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        //else
        //    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        var weahter = findViewById<TextView>(R.id.weahter);
        weahter.visibility = View.VISIBLE;
        var sst: String = "";
        if (weekd.today) {
            if (weekd.is_raining())
                sst += "Rain, ";
            if (weekd.is_day)
                sst += "Day";
            else
                sst += "Night";
        } else if (weekd.is_raining())
            sst += "Rain";
        sst += String.format(
            " (${weekd.min_temp}°C - ${weekd.max_temp}°C) at %.1f,%.1f",
            latt,
            longt
        );
        weahter.text = sst;
        var iview = findViewById<ImageView>(R.id.imageView);
        iview.visibility = View.VISIBLE;
        iview.setImageDrawable(weekd.wdraw);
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
        if(share_progress && progresses.size > 0) {
            val v2 = (base94.timetable_atlas[progress_version]).toString();
            final.append(v2);
        }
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

        if(share_progress && progresses.size > 0)
        {
            val prset = ArrayList<String>();
            for(prog in progresses)
            {
                for(exm in prog.exams) {
                    prset.add(exm.exam_name);
                    prset.add(exm.exam_year);
                }
            }

            val pset = prset.toSet();
            val par = pset.toTypedArray();

            for (i in 0 until pset.size) {
                val s = par[i];
                final.append(s);
                final.append("~");
            }
            final.append("^");

            progresses.forEach { progress ->
                val str = progress.describe(sar, par);
                final.append(str);
                final.append("^");
            }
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
        val tur: Uri = "content://com.glorboflorbo.focusfinder/$person_name.fff".toUri();
        val sh_intent = Intent(Intent.ACTION_SEND)
        sh_intent.type = "text/plain";
        sh_intent.putExtra(Intent.EXTRA_STREAM, tur);
        sh_intent.clipData = ClipData.newRawUri("Attachment", tur);
        sh_intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

        val ci = Intent.createChooser(sh_intent, "Share via");
        ci.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(ci);
        //var cp : ClipData = ClipData.newPlainText("Timetable Share", output);
        Log.println(Log.DEBUG, "tg", "compressed day:   ${output}");
        Log.println(Log.DEBUG, "tg", "uncompressed day: ${final.toString()}");
    }

    fun forecast_update_texts() {
        val tview = findViewById<TextView>(R.id.view8);
        var dm = date.get(Calendar.DAY_OF_MONTH);
        val sdfmt = day_to_sdfmt(dm);
        val s = sdfmt.format(date.getTime());
        tview.text = s;

        var weahter = findViewById<TextView>(R.id.weahter2);
        weahter.visibility = View.VISIBLE;
        var sst: String = "";
        sst += String.format("Currently ${current_temp}°C at %.1f,%.1f", latt, longt);
        weahter.text = sst;

        val wk = current_week_id();
        var d = date.get(Calendar.DAY_OF_WEEK) - 2;
        if (d < 0)
            d = 6;
        var weekd = wdays[d + wk*7];
        if (weekd == null) {
            var iview = findViewById<ImageView>(R.id.imageView2);
            iview.visibility = View.GONE;

            val shw = findViewById<ScrollView>(R.id.scroll_view3);
            shw.visibility = View.GONE;
            val lln = findViewById<LinearLayout>(R.id.ll_nodata);
            lln.visibility = View.VISIBLE;

            return;
        }
        val shw = findViewById<ScrollView>(R.id.scroll_view3);
        shw.visibility = View.VISIBLE;
        val lln = findViewById<LinearLayout>(R.id.ll_nodata);
        lln.visibility = View.GONE;

        var iview = findViewById<ImageView>(R.id.imageView2);
        iview.visibility = View.VISIBLE;
        iview.setImageDrawable(weekd.wdraw);

        for (i in 0 until 9) {
            wviews[i]!!.render(weekd.time[i]!!);
        }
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

    fun wview_clear(wview: WebView) {
        wview.clearHistory();
        wview.clearCache(true);
        wview.loadUrl("about:blank");
        wview.onPause();
        wview.pauseTimers();
    }
    fun news_reload()
    {
        cache_view?.all_articles?.hasActiveObservers()
        try {
            cache_view?.all_articles?.removeObserver(article_observer);
        } catch (e: Exception) {
        }
        news_sem.release();
        cache_view?.all_articles?.observe(this, article_observer);
    }
    fun news_thread()
    {
        val topics_str = shared_prefs?.getString("news_topics_list", null);
        val topics = if(topics_str.isNullOrEmpty()) emptyList() else topics_str.split(';');
        runOnUiThread {
            val txt = findViewById<TextView>(R.id.nview1);
            val dm = create_gregorian().get(Calendar.DAY_OF_MONTH);
            val sdfmt = day_to_sdfmt(dm);
            val s = sdfmt.format(create_gregorian().getTime());
            txt.text = s;

            findViewById<LinearLayout>(R.id.news_view).visibility = View.GONE;
            if(topics.isEmpty())
            {
                findViewById<LinearLayout>(R.id.news_loading).visibility = View.GONE;
                findViewById<LinearLayout>(R.id.news_error).visibility = View.VISIBLE;
                initialise_menu_spinner("News", findViewById<AppCompatSpinner>(R.id.mspinner2));
                return@runOnUiThread;
            }
            findViewById<LinearLayout>(R.id.news_loading).visibility = View.VISIBLE;
            findViewById<LinearLayout>(R.id.news_error).visibility = View.GONE;

            val prog = findViewById<ProgressBar>(R.id.progressBar2);
            prog.max = topics.size * 5;
        }
        Log.println(Log.DEBUG, "topics", "$topics_str and $topics");
        if(topics.isEmpty())
            return;
        var _th : Thread? = null;
        val th = thread(isDaemon = true, start = false) {
            cache_view?.clear_all_articles();
            val images = ArrayList<String>();
            val file = File(filesDir, "images");
            if(file.exists())
                file.deleteRecursively();
            file.mkdir()
            topics.forEachIndexed { i, topic ->
                runOnUiThread {
                    findViewById<ProgressBar>(R.id.progressBar2).progress = i*5;
                    val tex = findViewById<TextView>(R.id.nview2);
                    tex.text = "Loading topic $topic";
                }
                val articles = focus_news.topic_articles(topic, 5, {
                    runOnUiThread {
                        findViewById<ProgressBar>(R.id.progressBar2).progress += 1;
                    }
                }, images, file);
                for (article in articles) {
                    Log.println(Log.DEBUG, "Got", "Article called ${article.title}");
                    Log.println(Log.DEBUG, "Summary", article.summary);
                    news_expect.incrementAndGet();
                    cache_view?.insert_article(article);
                }
            }
            runOnUiThread {
                news_reload();
            }
        }
        _th = th;
        _th.start();
    }
    fun news_load(articles_raw : List<news_article>)
    {
        val articles = articles_raw.toList();
        runOnUiThread {
            val txt = findViewById<TextView>(R.id.nview1);
            val dm = create_gregorian().get(Calendar.DAY_OF_MONTH);
            val sdfmt = day_to_sdfmt(dm);
            val s = sdfmt.format(create_gregorian().getTime());
            txt.text = s;

            findViewById<LinearLayout>(R.id.news_loading).visibility = View.GONE;
            findViewById<LinearLayout>(R.id.news_view).visibility = View.VISIBLE;
            findViewById<LinearLayout>(R.id.news_error).visibility = View.GONE;

            val btn = findViewById<Button>(R.id.share24);
            btn.setOnClickListener {
                set_ContentView(R.layout.activity_settings);
                settings_update();
            }

            val inf = findViewById<Button>(R.id.share25);
            inf.setOnClickListener {
                AlertDialog.Builder(this).setTitle("News Information").setMessage("Tells you the news of today.\nRecaches at 7:00 AM every day.\nProvided by BBC news.").setPositiveButton(android.R.string.ok, null).show();
            }
            initialise_menu_spinner("News", findViewById<AppCompatSpinner>(R.id.mspinner));
        }
        val unique_topics_al = ArrayList<String>();
        Log.println(Log.DEBUG, "loading", "loading news");
        for(article in articles)
        {
            Log.println(Log.DEBUG, "Got", "Article called ${article.title}");
            Log.println(Log.DEBUG, "Summary", article.summary);
            unique_topics_al.add(article.topic);
        }
        val unique_topics = unique_topics_al.distinct().sortedWith(
            compareBy(String.CASE_INSENSITIVE_ORDER, { it })
        );
        runOnUiThread {
            var current_pos = 0;
            var current_articles = articles.filter { it.topic == unique_topics[current_pos] }
            val adapt = article_adapter(this, current_articles);
            val rec = findViewById<RecyclerView>(R.id.articles_view);
            var ly : LinearLayoutManager = LinearLayoutManager(this);
            rec.layoutManager = ly;
            rec.adapter = adapt;


            val spn = findViewById<Spinner>(R.id.spinner5);
            val aa = ArrayAdapter<String>(this, R.layout.spinner_main_layout, unique_topics);
            aa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spn.adapter = aa;
            spn.post {
                spn.onItemSelectedListener = object : OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, selc: View?, pos: Int, id: Long) {
                        if(current_pos == pos)
                            return;
                        current_pos = pos;
                        current_articles = articles.filter { it.topic == unique_topics[current_pos] }
                        adapt.change_topic(current_articles);
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {
                        return;
                    }
                }
                spn.setSelection(current_pos);
            }
        }
    }
    fun news_update()
    {
        //news_thread();
        news_expect.set(0);
        news_reload();
    }
    data class line_info(val b : Float, val yi : Float, val mx : Float, val my : Float)
    fun line_of_best_fit(exams : ArrayList<focus_progress_exam>, gi : Int, fx : (Int) -> Float, fy : (Int) -> Float) : line_info
    {
        var sx = 0f;
        var sy = 0f;
        var sxiy = 0f;
        var sx2 = 0f;
        val n=exams.size;
        for (i in 0 until n)
        {
            val ex = exams[i];
            val grade = focus_progress_lesson.grade_id(gi, ex.grade);
            val x = fx(i);
            val y = fy(grade);
            sx += x;
            sy += y;
            sx2 += x*x;
            sxiy += y*x;
        }
        val sxy = sxiy - (sx*sy)/n;
        val sxx = sx2 - (sx*sx)/n;

        val mx = sx/n.toFloat();
        val my = sy/n.toFloat();
        val b : Float;
        if(sxx == 0f)
            b = 0f;
        else
            b = sxy/sxx;
        val yi = (-mx) * b + my;
        return line_info(b, yi, mx, my);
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

        val g_paint : Paint = Paint().apply {
            setARGB(255, 0x3A, 0x62, 0x4C);
            style = Paint.Style.STROKE;
            pathEffect = DashPathEffect(floatArrayOf(5f, 5f, 5f, 5f), 0f);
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
                g_paint.strokeWidth = 3f * px;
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

                val lbf = line_of_best_fit(exms, lesson.grading_id, {
                    //val w = if (n == 1) width / 2 else ((width*it) / (n-1));
                    //val x = w * px + 80f * px;
                    //x + padx;
                    it+1f;
                }, {
                    //canvas.height - (canvas.height / (ny+1f)) * (it+1f);
                    ny-it.toFloat();
                }).let { line_info(it.b, it.yi, it.mx, it.my) };

                val trfx = {
                    v : Float ->
                    val w = if (n == 1) ((width*(v-1f)) / (1f)); else ((width*(v-1f)) / (n-1));
                    80f * px + w + padx;
                }
                val trfy = {
                    v : Float ->
                    ((canvas.height-pady) / (ny+1f)) * (ny-v+1f);
                }

                val tx = trfx(lbf.mx);
                val ty = trfy(lbf.my);
                val xb : Float = trfy((-1f * lbf.b + lbf.yi));

                val xrb : Float = trfy(((n+10f) * lbf.b + lbf.yi));

                Log.println(Log.DEBUG, "xa1", "${1 * lbf.b + lbf.yi}, ${lbf.b}, ${lbf.yi}, ${xb}, ${xrb}, ${trfx(-1f)}");

                canvas.withClip(padx, 18f*px, canvas.width-padx, (canvas.height-pady)-18f*px, {
                    canvas.drawLine(trfx(-1f), xb, trfx(n+10f), xrb, g_paint);
                    //canvas.drawCircle(tx, ty, 5f, hg_paint);
                })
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

        val lbf = line_of_best_fit(exms, lesson.grading_id, {
            //val w = if (n == 1) width / 2 else ((width*it) / (n-1));
            //val x = w * px + 80f * px;
            //x + padx;
            it+1f;
        }, {
            //canvas.height - (canvas.height / (ny+1f)) * (it+1f);
            ny-it.toFloat();
        });

        val xbf : Float = ((exms.size + 1f) * lbf.b + lbf.yi);
        val xb : Int = xbf.roundToInt();
        Log.println(Log.DEBUG, "xb", "${xb} ${ny-xb} ${ny-xb+1} ${xbf}");
        val grade = focus_progress_lesson.grade_from_id(lesson.grading_id, (ny-xb).coerceIn(0,
            focus_progress_lesson.grades[lesson.grading_id].size));

        findViewById<TextView>(R.id.predicted_grade).text = grade;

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
    fun progress_update_done()
    {
        runOnUiThread {
            current_lesson = 0;
            val tl_lessons = findViewById<TabLayout>(R.id.tl_lessons);
            tl_lessons.removeAllTabs();

            for(p in progresses) {
                val lesson = p.lesson_name;
                val tab = tl_lessons.newTab();
                val view = TextView(this);
                view.text = lesson;
                view.setTextColor(resources.getColor(R.color.separator, this.theme));
                TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                    view, 1, 120, 1, TypedValue.COMPLEX_UNIT_DIP
                );
                view.gravity = Gravity.CENTER;
                view.maxLines = 2;
                tab.customView = view;
                tl_lessons.addTab(tab);
            }

            if(progresses.size > 0)
            {
                val p = tl_lessons.getTabAt(current_lesson)!!;
                p.select();
            }

            val sf = findViewById<SurfaceView>(R.id.surfaceView);
            if(progresses.isNotEmpty())
                progress_draw_graph(true);
            else {
                findViewById<ScrollView>(R.id.scroll_data).visibility = View.GONE;
            }
        }
    }
    @SuppressLint("ClickableViewAccessibility")
    fun progress_update()
    {
        current_lesson = 0;
        val txt = findViewById<TextView>(R.id.pview1);
        val dm = create_gregorian().get(Calendar.DAY_OF_MONTH);
        val sdfmt = day_to_sdfmt(dm);
        val s = sdfmt.format(create_gregorian().getTime());
        txt.text = s;

        val btn = findViewById<Button>(R.id.share26);
        btn.setOnClickListener {
            set_ContentView(R.layout.activity_settings);
            settings_update();
        }

        val spn = findViewById<Spinner>(R.id.pspinner1);

        val tl_lessons = findViewById<TabLayout>(R.id.tl_lessons);
        tl_lessons.removeAllTabs();

        tl_lessons.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(p0: TabLayout.Tab?) {
                current_lesson = tl_lessons.selectedTabPosition;
                progress_draw_graph(true);
            }

            override fun onTabUnselected(p0: TabLayout.Tab?) {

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
            view.setTextColor(resources.getColor(R.color.separator, this.theme));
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
        }

        val sf = findViewById<SurfaceView>(R.id.surfaceView);
        if(progresses.isNotEmpty())
            progress_draw_graph(false);
        else {
            findViewById<ScrollView>(R.id.scroll_data).visibility = View.GONE;
        }

        val items : Array<String> = Array<String>(friends.size+1, {
            if(it == 0)
                "Your timetable";
            else
                "${friends[it-1].person_name!!}'s timetable";
        });
        var aa = ArrayAdapter<String>(this, R.layout.spinner_main_layout, items);
        aa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spn.adapter = aa;
        spn.post {
            spn.onItemSelectedListener = object : OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, selc: View?, pos: Int, id: Long) {
                    if((pos-1) == cur_selced)
                        return;
                    nclear_ui.set(true);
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
        drw.setColor(resources.getColor(R.color.separator));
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
    fun update_flashcard(flashcard : flashcard_entry, answer : Boolean)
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

        update_flashcard(card, answer);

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
                update_flashcard(card, answer);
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
        drw.setColor(resources.getColor(R.color.separator));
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
    fun flashcards_resume(fctx : flashcard_context)
    {
        runOnUiThread {
            initialise_menu_spinner("Flashcards", findViewById<AppCompatSpinner>(R.id.fmspinner));


            val import_button = findViewById<Button>(R.id.sbutton6);
            import_button.setOnClickListener {
                add_deck_lambda = {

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
                    val reserved = "|\\?*<\":>+[]/'.";
                    val file_name = deck.deck_name.map {
                        if(it.isWhitespace()) "_" else if(it in reserved) null else it;
                    }.filterNotNull().joinToString("").lowercase() + ".bff";
                    export_flashcards.launch(file_name);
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
        cache_view?.all_flashcards?.hasActiveObservers()
        try {
            cache_view?.all_flashcards?.removeObserver(flash_observer);
        } catch (e: Exception) {
        }
        flash_sem.release();
        cache_view?.all_flashcards?.observe(this, flash_observer);
    }
    fun transit_update_list(cur_view: List<bus_stop_ids>) {
        val spnr = findViewById<Spinner>(R.id.spinner3);
        if (spnr.adapter != null) {
            val aa = spnr.adapter as transit_array_adapter;
            val items: ArrayList<bus_stop_ids> = ArrayList<bus_stop_ids>(cur_view.size + 1);
            for (i in 0 until cur_view.size + 1) {
                if (i == cur_view.size)
                    items.add(
                        bus_stop_ids(
                            "",
                            "Delete a bus stop",
                            bus_stop_filter_list(emptyList())
                        )
                    );
                else
                    items.add(
                        bus_stop_ids(
                            cur_view[i].stop_id,
                            cur_view[i].readable_name,
                            cur_view[i].filter
                        )
                    );
            }
            aa.update_items(items);
            spnr.setSelection(cur_view.size);
        } else {
            val items: ArrayList<bus_stop_ids> = ArrayList<bus_stop_ids>(cur_view.size + 1);
            for (i in 0 until cur_view.size + 1) {
                if (i == cur_view.size)
                    items.add(
                        bus_stop_ids(
                            "",
                            "Delete a bus stop",
                            bus_stop_filter_list(emptyList())
                        )
                    );
                else
                    items.add(
                        bus_stop_ids(
                            cur_view[i].stop_id,
                            cur_view[i].readable_name,
                            cur_view[i].filter
                        )
                    );
            }
            var aa = transit_array_adapter(this, R.layout.spinner_main_layout, items);
            aa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spnr.adapter = aa;
            spnr.setSelection(cur_view.size);

            spnr.post {
                spnr.onItemSelectedListener = object : OnItemSelectedListener {
                    override fun onItemSelected(
                        p0: AdapterView<*>?,
                        p1: View?,
                        p2: Int,
                        p3: Long
                    ) {
                        if (p2 == aa.items.size - 1)
                            return;

                        spnr.setSelection(aa.items.size - 1);

                        val stop_id = aa.items[p2].stop_id;

                        aa.items.removeAt(p2);
                        aa.items_string.removeAt(p2);

                        aa.notifyDataSetChanged();

                        spnr.setSelection(aa.items.size - 1);

                        val len = aa.items.size - 1;
                        cache_view?.delete_stop(stop_id);
                        Log.println(Log.DEBUG, "len: $len", "data");
                        if (len == 0) {
                            bus_stopped.acquire();
                            set_ContentView(R.layout.activity_transit_loader);
                            transit_loader_update();
                        }
                    }

                    override fun onNothingSelected(p0: AdapterView<*>?) {

                    }
                }
            }
        }
        bus_stopped.release();
    }

    fun init_map(stop: bus_stop) {
        val webview = findViewById<WebView>(R.id.mapview);
        webview.onResume();
        webview.resumeTimers();
        webview.settings.javaScriptEnabled = true;
        webview.settings.domStorageEnabled = true;

        val ex = findViewById<Button>(R.id.exit_map);
        ex.setOnClickListener {
            wview_clear(webview);
            if (cache_view?.all_stops?.value?.size == 0) {
                set_ContentView(R.layout.activity_transit_loader);
                transit_loader_update();
            } else {
                // nah
                set_ContentView(R.layout.activity_transit);
                transit_update();
            }
        }


        webview.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                return false;
            }
        }
        webview.loadUrl("https://www.bluestarbus.co.uk/live/${stop.stop_id}");
    }

    inner class transit_map(val th: Thread, val ct: CountDownTimer) : transit_onclick() {
        override fun onClickId(stop: bus_stop, id: Int) {
            th.interrupt();
            ct.cancel();
            alive_sem.acquire();
            bus_stopped.acquire();

            set_ContentView(R.layout.activity_transit_map);

            init_map(stop);

            //init_login_nt();
            //ui_timetable();
        }

    }

    fun transit_update_post(th: Thread, ct: CountDownTimer) {
        val exb = findViewById<Button>(R.id.share18);
        exb.setOnClickListener {
            th.interrupt();
            ct.cancel();
            alive_sem.acquire();
            bus_stopped.acquire();
            init_login_nt();
            ui_timetable_both();
        }

        initialise_menu_spinner("Transit", findViewById<AppCompatSpinner>(R.id.spinner7), {
            th.interrupt();
            ct.cancel();
            alive_sem.acquire();
            bus_stopped.acquire();
        })

        var fcst = findViewById<Button>(R.id.share19);

        if (!weather)
            fcst.visibility = View.GONE;
        else
            fcst.visibility = View.VISIBLE;
        fcst.setOnClickListener {
            th.interrupt();
            ct.cancel();
            alive_sem.acquire();
            bus_stopped.acquire();
            set_ContentView(R.layout.activity_weather);
            forecast_update();
        }

        val addn = findViewById<Button>(R.id.share21);
        addn.setOnClickListener {
            th.interrupt();
            ct.cancel();
            alive_sem.acquire();
            bus_stopped.acquire();
            set_ContentView(R.layout.activity_transit_loader);
            transit_loader_update();
        }

        var set = findViewById<Button>(R.id.share22);
        set.setOnClickListener {
            th.interrupt();
            ct.cancel();
            alive_sem.acquire();
            bus_stopped.acquire();
            set_ContentView(R.layout.activity_settings);
            settings_update();
        }

        cache_view?.all_stops?.hasActiveObservers()
        try {
            cache_view?.all_stops?.removeObserver(stop_observer);
        } catch (e: Exception) {
        }
        bus_stopped.release();
        cache_view?.all_stops?.observe(this, stop_observer);
    }
    fun fetch_bus_stop(stop_id : String) : String? {
        val stop_url : String = "https://www.bluestarbus.co.uk/stops/$stop_id";
        val url = URL(stop_url);
        Log.println(Log.DEBUG, "tg", "url: ${url.toURI()}");
        var url_res : String? = null;
        with(url.openConnection() as HttpsURLConnection)
        {
            setRequestProperty("User-Agent", "curl/7.81.0");
            val _t = responseCode;
            Log.println(Log.DEBUG, "lg", "code $_t for bus stop");
            val reader = getInputStream().bufferedReader();
            var line: String = reader.readText();
            url_res = line;
        }
        return url_res;
    }
    fun transit_item_body(s_i : String, s : String, c : String) : String
    {
        val name = s.substring(s.indexOf("<$s_i class=\"$c\"") + 10 + s_i.length + c.length);
        val name_end = name.substring(name.indexOf(">") + 1);
        val name_data = name_end.substring(0, name_end.indexOf("</$s_i>"));
        return name_data;
    }
    fun transit_h1_body(s : String, c : String) : String
    {
        return transit_vs(transit_item_body("h1", s, c));
    }
    fun transit_ol_body(s : String, c : String) : String
    {
        return transit_item_body("ol", s, c);
    }
    fun transit_vs(s : String) : String
    {
        return s.replace("\\s+".toRegex(), " ").lines().joinToString("").trim();
    }
    data class bus_stop_departure(val name : String, val desc : String, val arrival : String);
    data class bus_stop(val stop_name : String, val stop_busses : List<String>, val stopf_busses : List<String>, val stop_deps : List<bus_stop_departure>, val filter : ArrayList<String>, val stop_id : String);
    fun transit_do_thread(data_live : List<bus_stop_ids>)
    {
        val datac = data_live.toList();
        var _th : Thread? = null;
        var ct : CountDownTimer? = null;
        val th = thread(isDaemon = true, start = false) {
            Log.println(Log.DEBUG, "len", "l ${datac.size}");

            runOnUiThread {
                val pb = findViewById<ProgressBar>(R.id.progressBar);
                pb.max = transit_refresh*100;
                ct = object : CountDownTimer((transit_refresh*1000).toLong(), 10) {
                    override fun onFinish() {
                        this.start();
                    }

                    override fun onTick(p0: Long) {
                        pb.progress = (p0 / 10).toInt();
                    }

                };
                ct.start();
                transit_update_post(_th!!, ct);
                val adapt = transit_adapter(transit_map(_th!!, ct), cache_view!!, this);
                val ta = findViewById<RecyclerView>(R.id.rec_transit);
                var ly : LinearLayoutManager = LinearLayoutManager(ta.context);
                ta.layoutManager = ly;
                val did = DividerItemDecoration(ta.context, ly.getOrientation());
                val drw = GradientDrawable();
                drw.setSize(1, 2);
                drw.setColor(ta.context.resources.getColor(R.color.separator));
                did.setDrawable(drw);
                ta.addItemDecoration(did);
                ta.adapter = adapt;
            }

            while(true) {

                var _i : Boolean = false;
                /*runOnUiThread {
                    val ta = findViewById<RecyclerView>(R.id.rec_transit);
                    val adapt = ta.adapter as transit_adapter;
                    adapt.clear_stops();
                }*/
                //val stops: ArrayList<bus_stop> = ArrayList<bus_stop>();
                for (i in 0 until datac.size) {
                    //Log.println(Log.DEBUG, "fetch", "data i $i");
                    try {
                        val deps: ArrayList<bus_stop_departure> = ArrayList<bus_stop_departure>();
                        val busses: ArrayList<String> = ArrayList<String>();
                        val fbusses = ArrayList<String>();
                        val data = fetch_bus_stop(datac[i].stop_id)!!;
                        val name_data = transit_h1_body(data, "place-info-banner__name");

                        Log.println(Log.DEBUG, "name", "stop name : $name_data");

                        val pstops_list =
                            data.substring(data.indexOf("place-info-banner__block-list"));
                        val astops_list = pstops_list.substring(pstops_list.indexOf(">") + 1);

                        val stops_list = astops_list.split("<div class=\"line-block__contents\">");
                        Log.println(Log.DEBUG, "stops_list cnt : ", "${stops_list.size}");
                        for (s in stops_list.stream().skip(1)) {
                            val stop_data =
                                s.substring(0, s.indexOf("</div>")).replace("\n", " ").trim();
                            Log.println(Log.DEBUG, "stop has", "stop $stop_data");
                            busses.add(stop_data);
                            if (stop_data in special_busses)
                                fbusses.add(stop_data);
                        }

                        if (data.indexOf("There are no departures available for this stop at the moment.") < 0) {
                            val depb = transit_ol_body(data, "departure-board");
                            val depb_list = depb.split("departure-board__item");

                            for (s in depb_list.stream().skip(1)) {
                                val entry = s.substring(s.indexOf(">") + 1);

                                val name = transit_item_body("div", entry, "single-visit__name");
                                val desc =
                                    transit_item_body("div", entry, "single-visit__description");
                                val arriv_body =
                                    transit_item_body("div", entry, "single-visit__arrival-time");

                                var arriv =
                                    arriv_body.substring(arriv_body.indexOf("<div class=\"single-visit__arrival-time__cell\">") + 46);

                                var cancelled = false;
                                try {
                                    val cicon =
                                        transit_item_body("div", entry, "single-visit__icon");
                                    cancelled = cicon.contains("Cancelled");
                                } catch (e: Exception) {
                                }

                                if (cancelled) arriv = "Cancelled";
                                deps.add(bus_stop_departure(name, desc, arriv));
                                Log.println(
                                    Log.DEBUG,
                                    "data",
                                    "bus $name desc $desc arrival time $arriv"
                                )
                            }
                        }

                        val bstop = bus_stop(name_data, busses.toList(), fbusses, deps.toList(), ArrayList(datac[i].filter.bus_id), datac[i].stop_id);

                        runOnUiThread {
                            val ta = findViewById<RecyclerView>(R.id.rec_transit);
                            val adapt = ta.adapter as transit_adapter;
                            adapt.change_stop(bstop, i);
                            //adapt.add_stop(bstop);
                        }
                        //Log.println(Log.DEBUG, "data", data);
                    } catch (e: Exception) {
                        if(e is InterruptedException || e is InterruptedIOException) {
                            _i = true;
                            break;
                        }
                        Log.println(Log.DEBUG, "err", "${e.message}, ${e.printStackTrace()}");
                    }
                }
                if(_i)
                    break;
                try {
                    runOnUiThread {
                        ct!!.cancel();
                        ct.start();
                    }
                    Thread.sleep((transit_refresh * 1000).toLong());
                } catch (e: Exception) {
                    if(e is InterruptedException || e is InterruptedIOException)
                        break;
                }
            }
            alive_sem.release();
            Log.println(Log.DEBUG, "alive", "interrupted");
        };
        _th = th;
        th.start();
    }
    fun transit_update()
    {
        val text_v16 = findViewById<TextView>(R.id.view16);
        var dm = create_gregorian().get(Calendar.DAY_OF_MONTH);
        val sdfmt = day_to_sdfmt(dm);
        val s = sdfmt.format(create_gregorian().getTime());
        text_v16.text = s;

        //transit_update_post();
        try {
            cache_view?.all_stops?.removeObserver(stop_observer);
        }catch(e : Exception) {}
        Log.println(Log.DEBUG, "busdata", "release");
        bus_data.release();
        cache_view?.all_stops?.observe(this, stop_observer);
        //bus_data.release();
    }
    fun transit_loader_update()
    {
        val webview = findViewById<WebView>(R.id.wviewt);
        webview.onResume();
        webview.resumeTimers();
        webview.settings.javaScriptEnabled = true;
        webview.settings.domStorageEnabled = true;
        val exb = findViewById<Button>(R.id.share11);
        exb.setOnClickListener {
            wview_clear(webview);
            init_login_nt();
            ui_timetable_both();
        }

        initialise_menu_spinner("Transit", findViewById<AppCompatSpinner>(R.id.spinner6), {
            wview_clear(webview);
        });

        var fcst = findViewById<Button>(R.id.share12);

        if(!weather)
            fcst.visibility = View.GONE;
        else
            fcst.visibility = View.VISIBLE;
        fcst.setOnClickListener {
            wview_clear(webview);
            set_ContentView(R.layout.activity_weather);
            forecast_update();
        }

        var back = findViewById<Button>(R.id.share14);
        back.setOnClickListener {
            webview.goBack();
        }
        var fwd = findViewById<Button>(R.id.share16);
        fwd.setOnClickListener {
            webview.goForward();
        }
        var selc = findViewById<Button>(R.id.share17)
        selc.setOnClickListener {
            var url_s = webview.url;
            if(url_s == null)
            {
                AlertDialog.Builder(this).setTitle("URL Error").setMessage("No URL was able to be recieved, please reload the transit page.").setPositiveButton(android.R.string.ok, null).show();
                return@setOnClickListener;
            }
            if(url_s.startsWith("https://www.bluestarbus.co.uk/stops/") == false)
            {
                AlertDialog.Builder(this).setTitle("Wrong URL").setMessage("The current URL was formatted incorrectly. Did you follow the steps for choosing a bus stop correctly?").setPositiveButton(android.R.string.ok, null).show();
                return@setOnClickListener;
            }
            Log.println(Log.DEBUG, "rl", "$url_s");
            url_s = url_s.removePrefix("https://www.bluestarbus.co.uk/stops/");
            val idx = url_s.indexOf('/');
            if(idx >= 0)
                url_s = url_s.substring(0, idx-1);

            Log.println(Log.DEBUG, "rl", "stop id $url_s");
            webview?.evaluateJavascript("(function(){let return_val = \"\"; try { const welcome_string = document.getElementsByClassName(\"place-info-banner__name\")[0].textContent.trim(); return_val = welcome_string; } catch(e) {} return return_val;})();", object : ValueCallback<String?> {
                override fun onReceiveValue(p0: String?) {
                    var ustring = JSONTokener(p0).nextValue() as String;
                    ustring = ustring.replace("\\s+".toRegex(), " ").lines().joinToString("").trim();
                    Log.println(Log.DEBUG, "recname", "rec ${p0} real ${ustring}");
                    //fi.handle_user(p0!!);
                    mod_count.addAndGet(1);
                    cache_view?.insert_stop(bus_stop_ids(url_s, ustring, bus_stop_filter_list(emptyList())));
                    runOnUiThread {
                        set_ContentView(R.layout.activity_transit);
                        transit_update();
                    }
                }
            });
        }

        var info = findViewById<Button>(R.id.share15)
        info.setOnClickListener {
            AlertDialog.Builder(this).setTitle("Information").setMessage("Select a bus stop and press departures. Once a bus stop is selected, press the button \"SELECTED\"").setPositiveButton(android.R.string.ok, null).show();
            //Toast.makeText(this, "Select a bus stop and press departures. Once a bus stop is selected, press the button \"SELECTED\"", Toast.LENGTH_LONG).show();
        }
        webview.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                view.loadUrl(request.url.toString());
                return false;
            }
        }
        webview.loadUrl("https://www.bluestarbus.co.uk/explore?center=${latt}%2C${longt}&zoom=16.24");
    }
    fun forecast_dadvance()
    {
        val wk = current_week_id();
        if (date.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY || wk != 1) {
            if(date.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)
            {
                date.timeInMillis = week_starts[wk+1]!!.timeInMillis;
                date.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
            }
            else date.add(Calendar.DATE, 1);
            forecast_update_texts();
        }
    }
    fun forecast_ddecr()
    {
        val wk = current_week_id();
        if (date.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY || wk != 0) {
            if(date.get(Calendar.DAY_OF_WEEK) == Calendar.MONDAY)
            {
                date.timeInMillis = week_starts[wk-1]!!.timeInMillis;
                date.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
            }
            else date.add(Calendar.DATE, -1);
            forecast_update_texts();
        }
    }
    fun forecast_wstart()
    {
        if(date.get(Calendar.DAY_OF_WEEK) == Calendar.MONDAY)
        {
            val wk = current_week_id();
            if(wk > 0)
                date.timeInMillis = week_starts[wk-1]!!.timeInMillis;
        }
        date.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        forecast_update_texts();
    }
    fun forecast_wend()
    {
        if(date.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)
        {
            val wk = current_week_id();
            if(wk < 1)
                date.timeInMillis = week_starts[wk+1]!!.timeInMillis;
        }
        date.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
        forecast_update_texts();
    }
    fun forecast_wreset()
    {
        val tst = create_gregorian();
        val wk = week_id_of(tst);
        date.timeInMillis = week_starts[wk]!!.timeInMillis;
        date.set(Calendar.DAY_OF_WEEK, tst.get(Calendar.DAY_OF_WEEK));
        forecast_update_texts();
    }
    @SuppressLint("ClickableViewAccessibility")
    fun forecast_update()
    {
        wviews[0] = weather_view(findViewById<TextView>(R.id.wvdata1), findViewById<TextView>(R.id.wpdata1), findViewById<TextView>(R.id.wddata1), findViewById<ImageView>(R.id.wicon1), findViewById<TextView>(R.id.wtdata1));
        wviews[1] = weather_view(findViewById<TextView>(R.id.wvdata2), findViewById<TextView>(R.id.wpdata2), findViewById<TextView>(R.id.wddata2), findViewById<ImageView>(R.id.wicon2), findViewById<TextView>(R.id.wtdata2));
        wviews[2] = weather_view(findViewById<TextView>(R.id.wvdata3), findViewById<TextView>(R.id.wpdata3), findViewById<TextView>(R.id.wddata3), findViewById<ImageView>(R.id.wicon3), findViewById<TextView>(R.id.wtdata3));
        wviews[3] = weather_view(findViewById<TextView>(R.id.wvdata4), findViewById<TextView>(R.id.wpdata4), findViewById<TextView>(R.id.wddata4), findViewById<ImageView>(R.id.wicon4), findViewById<TextView>(R.id.wtdata4));
        wviews[4] = weather_view(findViewById<TextView>(R.id.wvdata5), findViewById<TextView>(R.id.wpdata5), findViewById<TextView>(R.id.wddata5), findViewById<ImageView>(R.id.wicon5), findViewById<TextView>(R.id.wtdata5));
        wviews[5] = weather_view(findViewById<TextView>(R.id.wvdata6), findViewById<TextView>(R.id.wpdata6), findViewById<TextView>(R.id.wddata6), findViewById<ImageView>(R.id.wicon6), findViewById<TextView>(R.id.wtdata6));
        wviews[6] = weather_view(findViewById<TextView>(R.id.wvdata7), findViewById<TextView>(R.id.wpdata7), findViewById<TextView>(R.id.wddata7), findViewById<ImageView>(R.id.wicon7), findViewById<TextView>(R.id.wtdata7));
        wviews[7] = weather_view(findViewById<TextView>(R.id.wvdata8), findViewById<TextView>(R.id.wpdata8), findViewById<TextView>(R.id.wddata8), findViewById<ImageView>(R.id.wicon8), findViewById<TextView>(R.id.wtdata8));
        wviews[8] = weather_view(findViewById<TextView>(R.id.wvdata9), findViewById<TextView>(R.id.wpdata9), findViewById<TextView>(R.id.wddata9), findViewById<ImageView>(R.id.wicon9), findViewById<TextView>(R.id.wtdata9));

        val rref = findViewById<Button>(R.id.ashare2);
        rref.setOnClickListener {
            set_ContentView(R.layout.activity_settings);
            settings_update();
        }

        initialise_menu_spinner("Forecast", findViewById<AppCompatSpinner>(R.id.spinner8));

        val ainfo = findViewById<Button>(R.id.ainfo);
        val button2 = findViewById<Button>(R.id.abutton2);
        val button1 = findViewById<Button>(R.id.abutton);
        val button3 = findViewById<Button>(R.id.abutton3);
        var scv = findViewById<ScrollView>(R.id.scroll_view3);
        val lln = findViewById<LinearLayout>(R.id.ll_nodata);

        val exb = findViewById<Button>(R.id.share7);
        exb.setOnClickListener {
            init_login_nt();
            ui_timetable_both();
        }

        ainfo.setOnClickListener {
            AlertDialog.Builder(this).setTitle("Forecast Information").setMessage("The forecast temperature is not actual temperature, but rather apparent temperature as that is a more useful measure of temperature.").setPositiveButton(android.R.string.ok, null).show();
        }

        val trs = findViewById<Button>(R.id.share10);
        trs.setOnClickListener {
            if(cache_view?.all_stops?.value?.size == 0) {
                set_ContentView(R.layout.activity_transit_loader);
                transit_loader_update();
            }
            else
            {
                // nah
                set_ContentView(R.layout.activity_transit);
                transit_update();
            }
        }

        button2.setOnClickListener {
            forecast_ddecr();
        }
        button1.setOnClickListener {
            forecast_dadvance();
        }
        button3.setOnClickListener {
            forecast_wreset();
        }

        lln.setOnTouchListener(object : gesture_swipe(this) {
            override fun onClick(e: MotionEvent) {
                if(e.x < scv.width/8)
                    forecast_ddecr();
                else if(e.x > (scv.width*7) / 8)
                    forecast_dadvance();
            }
            override fun onSwipeRight() {
                forecast_ddecr();
            }

            override fun onDoubleClick(e : MotionEvent) {
                if(e.x < scv.width/8)
                    return forecast_wstart();
                else if(e.x > (scv.width*7)/8)
                    return forecast_wend();
                else
                    return forecast_wreset();
            }

            override fun onSwipeLeft() {
                forecast_dadvance();
            }
        })

        scv.setOnTouchListener(object : gesture_swipe(this) {
            override fun onClick(e: MotionEvent) {
                if(e.x < scv.width/8)
                    forecast_ddecr();
                else if(e.x > (scv.width*7) / 8)
                    forecast_dadvance();
            }
            override fun onSwipeRight() {
                forecast_ddecr();
            }

            override fun onDoubleClick(e : MotionEvent) {
                if(e.x < scv.width/8)
                    return forecast_wstart();
                else if(e.x > (scv.width*7)/8)
                    return forecast_wend();
                else
                    return forecast_wreset();
            }

            override fun onSwipeLeft() {
                forecast_dadvance();
            }
        })

        forecast_update_texts();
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
    fun settings_topic(id : String, bs : TextView, shp : ArrayList<String>)
    {
        assert(news_topics.contains(id));
        if(shp.contains(id))
            bs.setBackgroundColor(get_colour_id(this, R.attr.p_material_tertiary_10))
        else
            bs.setBackgroundColor(Color.TRANSPARENT);

        bs.setOnClickListener {
            if(shp.contains(id)) {
                bs.setBackgroundColor(Color.TRANSPARENT);
                shp.remove(id);
            }
            else {
                bs.setBackgroundColor(get_colour_id(this, R.attr.p_material_tertiary_10))
                shp.add(id);
            }

            val v =shp.joinToString(";");
            shared_prefs?.edit {
                putString("news_topics_list", v);
            }
        }
    }
    fun update_warn(warn_b : LinearLayout)
    {
        if(cur_weather_locale != weather_locale || cur_weather != weather)
            warn_b.visibility = View.VISIBLE;
        else
            warn_b.visibility = View.GONE;
    }
    fun settings_update()
    {
        val ldb = findViewById<Button>(R.id.share23);
        ldb.setOnClickListener {
            try
            {
                val options = GmsBarcodeScannerOptions.Builder()
                    .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                    .enableAutoZoom()
                    .build();

                val scanner = GmsBarcodeScanning.getClient(this)
                scanner.startScan().addOnSuccessListener { barcode ->
                    val data = barcode.rawValue;
                    load_friend_week_data(data!!);
                }.addOnCanceledListener {
                    // fuck you
                }.addOnFailureListener {
                    throw Exception("No Google play services, fallback mode enabled");
                }
            }catch(e : Exception) {
                val ii = IntentIntegrator(this);
                ii.setCameraId(0);
                ii.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE);
                ii.setPrompt("Scan a QR Code");
                ii.setOrientationLocked(false);
                ii.initiateScan();
            }
        }
        val v = shared_prefs?.getString("news_topics_list", null)?.split(";") ?: emptyList();
        val shp = ArrayList(v);
        settings_topic("Business", findViewById<TextView>(R.id.id_business), shp);
        settings_topic("Film", findViewById<TextView>(R.id.id_film), shp);
        settings_topic("Music", findViewById<TextView>(R.id.id_music), shp);
        settings_topic("Gaming", findViewById<TextView>(R.id.id_gaming), shp);
        settings_topic("Climate", findViewById<TextView>(R.id.id_climate), shp);
        settings_topic("Cost of living", findViewById<TextView>(R.id.id_costofliving), shp);
        settings_topic("Culture", findViewById<TextView>(R.id.id_culture), shp);
        settings_topic("Disability", findViewById<TextView>(R.id.id_disability), shp);
        settings_topic("Family & Education", findViewById<TextView>(R.id.id_familyedu), shp);
        settings_topic("Health", findViewById<TextView>(R.id.id_health), shp);
        settings_topic("Politics", findViewById<TextView>(R.id.id_politics), shp);
        settings_topic("Science & Environment", findViewById<TextView>(R.id.id_scienceenv), shp);
        settings_topic("Social media", findViewById<TextView>(R.id.id_socialmedia), shp);
        settings_topic("Technology", findViewById<TextView>(R.id.id_technology), shp);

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
        val nsh4 = findViewById<Button>(R.id.nrshare4);
        nsh4.setOnClickListener {
            val file = File(filesDir, "images");
            if(file.exists())
                Log.println(Log.DEBUG, "del", file.deleteRecursively().toString());
            cache_view?.clear_all_articles();
        }

        val lcn = findViewById<Button>(R.id.nshare23);
        lcn.setOnClickListener {
            set_ContentView(R.layout.activity_licences);
            licences_update();
        }

        val tri = findViewById<EditText>(R.id.editTextNumber);
        tri.setText(transit_refresh.toString());

        tri.setOnEditorActionListener { view, i, event ->
            if(i == EditorInfo.IME_ACTION_SEARCH ||
i == EditorInfo.IME_ACTION_DONE ||
                event != null &&
                event.getAction() == KeyEvent.ACTION_DOWN &&
                event.getKeyCode() == KeyEvent.KEYCODE_ENTER) {

                try {
                    val num = view.text.toString().toInt();
                    if(num !in 10..100)
                        throw Exception();

                    with(shared_prefs?.edit()!!)
                    {
                        putInt("transit_refresh", num);
                        apply();
                    }
                    transit_refresh = num;
                } catch (e : Exception)
                {
                    AlertDialog.Builder(this).setTitle("Invalid input").setMessage("The refresh rate must be an integer between 10 and 100.").setPositiveButton(android.R.string.ok, null).show();
                }
            }
            false;
        }
        val warn_b = findViewById<LinearLayout>(R.id.warning_ll);
        update_warn(warn_b);

        val wbox = findViewById<CheckBox>(R.id.weather_box);
        wbox.isChecked = cur_weather;
        wbox.setOnClickListener {
            val isc = wbox.isChecked;
            cur_weather = isc;
            update_warn(warn_b);
            with(shared_prefs?.edit()!!)
            {
                putBoolean("weather_enabled", isc);
                apply();
            }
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

        val sbox = findViewById<CheckBox>(R.id.checkBox78);
        sbox.isChecked = share_progress;
        sbox.setOnClickListener {
            val isc = sbox.isChecked;
            with(shared_prefs?.edit()!!)
            {
                putBoolean("share_progress", isc);
                apply();
            }
            share_progress = isc;
        }

        val vbox = findViewById<CheckBox>(R.id.checkBox76);
        vbox.isChecked = visibile_busses;
        vbox.setOnClickListener {
            val isc = vbox.isChecked;
            with(shared_prefs?.edit()!!)
            {
                putBoolean("visibile_busses", isc);
                apply();
            }
            visibile_busses = isc;
        }

        val w2box = findViewById<CheckBox>(R.id.checkBox3);
        w2box.isChecked = cur_weather_locale;
        w2box.setOnClickListener {
            val isc = w2box.isChecked;
            cur_weather_locale = isc;
            update_warn(warn_b);

            with(shared_prefs?.edit()!!)
            {
                putBoolean("weather_locale", isc);
                apply();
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
        val c = 6 - (if (!weather) 1 else 0);
        val items2 : Array<String> = Array<String>(c, {
            if(weather) {
                when (it) {
                    0 -> "Timetable";
                    1 -> "Forecast";
                    2 -> "Transit";
                    3 -> "News";
                    4 -> "Progress";
                    5 -> "Flashcards";
                    else -> "Unknown";
                }
            }
            else
            {
                when (it) {
                    0 -> "Timetable";
                    1 -> "Transit";
                    2 -> "News";
                    3 -> "Progress";
                    4 -> "Flashcards";
                    else -> "Unknown";
                }
            }
        });
        val i = items2.indexOf(cur);
        itg.setSelection(i);
        var aa2 = ArrayAdapter<String>(this, R.layout.spinner_main_layout, items2);
        aa2.setDropDownViewResource(R.layout.spinner_layout);
        itg.adapter = aa2;
        itg.post {
            itg.onItemSelectedListener = object : OnItemSelectedListener {
                override fun onItemSelected(
                    p0: AdapterView<*>?,
                    p1: View?,
                    p2: Int,
                    p3: Long
                ) {
                    if(p2 == i)
                        return;
                    when(p2)
                    {
                        items2.indexOf("Timetable") -> {
                            callback?.invoke();
                            init_login_nt();
                            ui_timetable_both();
                        }
                        items2.indexOf("Forecast") -> {
                            callback?.invoke();
                            set_ContentView(R.layout.activity_weather);
                            forecast_update();
                        }
                        items2.indexOf("Transit") -> {
                            callback?.invoke();
                            if(cache_view?.all_stops?.value?.size == 0) {
                                set_ContentView(R.layout.activity_transit_loader);
                                transit_loader_update();
                            }
                            else
                            {
                                // nah
                                set_ContentView(R.layout.activity_transit);
                                transit_update();
                            }
                        }
                        items2.indexOf("News") -> {
                            callback?.invoke();
                            set_ContentView(R.layout.activity_news);
                            news_update();
                        }
                        items2.indexOf("Progress") -> {
                            callback?.invoke();
                            set_ContentView(R.layout.activity_progress);
                            progress_update();
                        };
                        items2.indexOf("Flashcards") -> {
                            callback?.invoke();
                            set_ContentView(R.layout.activity_flashcards);
                            flashcards_update();
                        }
                    }
                }

                override fun onNothingSelected(p0: AdapterView<*>?) {

                }

            }
            itg.setSelection(i);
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
            var fcst = findViewById<Button>(R.id.share6);
            var trs = findViewById<Button>(R.id.share9);
            var spn = findViewById<Spinner>(R.id.spinner);
            spn.setSelection(cur_selced+1);

            initialise_menu_spinner("Timetable", itg);

            val items : Array<String> = Array<String>(friends.size+1, {
                if(it == 0)
                    "Your timetable";
                else
                    "${friends[it-1].person_name}'s timetable";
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
            fcst.setOnClickListener {
                set_ContentView(R.layout.activity_weather);
                forecast_update();
            }
            trs.setOnClickListener {
                if(cache_view?.all_stops?.value?.size == 0) {
                    set_ContentView(R.layout.activity_transit_loader);
                    transit_loader_update();
                }
                else
                {
                    // nah
                    set_ContentView(R.layout.activity_transit);
                    transit_update();
                }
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
            val tself = findViewById<TextView>(R.id.person);
            if(self_person)
                tself.text = "Your Timetable";
            else
                tself.text = "$person_name's Timetable";
            val tview = findViewById<TextView>(R.id.view7);
            val button2 = findViewById<Button>(R.id.button2);
            val button1 = findViewById<Button>(R.id.button);
            val button3 = findViewById<Button>(R.id.button3);
            var shareb = findViewById<Button>(R.id.share);

            var scv = findViewById<RecyclerView>(R.id.rv_timetable);

            var ly : LinearLayoutManager = LinearLayoutManager(this);
            scv.layoutManager = ly;
            val did = DividerItemDecoration(this, ly.orientation);
            val drw = GradientDrawable();
            drw.setSize(1, TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 1f, resources.displayMetrics).roundToInt());
            drw.setColor(resources.getColor(R.color.separator));
            did.setDrawable(drw);
            scv.addItemDecoration(did);
            scv.adapter = timetable_day_adapter(this);

            var lls = findViewById<View>(R.id.ll_timetable);
            var dm = date.get(Calendar.DAY_OF_MONTH);
            var rref = findViewById<Button>(R.id.share2);
            var spn = findViewById<Spinner>(R.id.spinner);
            val itg = findViewById<AppCompatSpinner>(R.id.spinner4);
            var vsp = findViewById<LinearLayout>(R.id.wther);
            var fcst = findViewById<Button>(R.id.share6);
            var trs = findViewById<Button>(R.id.share9);
            if(!weather)
                fcst.visibility = View.GONE;
            else
                fcst.visibility = View.VISIBLE;

            if(hide_friends)
                spn.visibility = View.GONE;
            else
                spn.visibility = View.VISIBLE;

            if(hide_friends && !weather)
                vsp.visibility = View.GONE;
            else
                vsp.visibility = View.VISIBLE;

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
            }
            fcst.setOnClickListener {
                set_ContentView(R.layout.activity_weather);
                forecast_update();
            }
            trs.setOnClickListener {
                if(cache_view?.all_stops?.value?.size == 0) {
                    set_ContentView(R.layout.activity_transit_loader);
                    transit_loader_update();
                }
                else
                {
                    // nah
                    set_ContentView(R.layout.activity_transit);
                    transit_update();
                }
            }*/
            //rref.setOnClickListener {
            //    cache_view?.clear_all();
            //    friends.clear();
            //    do_login();
            //}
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
            dta_start.time = timetable_day.desc_sdfmt.parse(timetable_day.desc_sdfmt.format(dt_start.getTime()));

            val dta_end = create_gregorian();
            dta_end.time = timetable_day.desc_sdfmt.parse(timetable_day.desc_sdfmt.format(dt_end.getTime()));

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
    data class weather_data(var a1 : Drawable, var a2 : Double, var a3 : Double, var a4 : Double);
    fun weather_hours_to_data(wh : Array<weather_hour?>) : weather_data
    {
        var code : Drawable? = null;
        var mtemp : Double = Double.MAX_VALUE;
        var mxtemp : Double = -Double.MAX_VALUE;
        var ps : Double = 0.0;
        var _prio = -1;
        for(i in 0 until wh.size)
        {
            val prio = when(wh[i]!!.wcode)
            {
                95, 96, 99 -> 9;
                85, 86 -> 8;
                in 70 .. 77 -> 8;
                56, 57, 66, 67 -> 7;
                63, 65 -> 6;
                82 -> 5;
                61, 81 -> 4;
                51, 53, 55, 80 -> 3;
                in 40..48 -> 2;
                1, 2, 3 -> 1;
                0 -> 0;
                else -> {
                    0;
                }
            }
            if(prio > _prio)
            {
                _prio = prio;
                code = wh[i]!!.wdraw;
            }
            if(mxtemp < wh[i]!!.temp)
                mxtemp = wh[i]!!.temp;
            if(mtemp > wh[i]!!.temp)
                mtemp = wh[i]!!.temp;
            ps += wh[i]!!.rainp;
        }
        return weather_data(code!!, mtemp, mxtemp, ps);
    }
    fun weather_code_to_url(weather_code : Int, is_day : Boolean) : String
    {
        return when (weather_code) {

            0 -> if (is_day) "CLEAR" else "CLEAR0"
            1 -> if (is_day) "PCLOUDY1" else "PCLOUDY0"

            2 -> if (is_day) "MCLOUDY1" else "MCLOUDY0"

            3 -> if (is_day) "MCLOUDY" else "MCLOUDY"

            45 -> if (is_day) "FOG1" else "FOG0"
            48 -> if (is_day) "FOG" else "FOG"

            51 -> if (is_day) "RAIN1" else "RAIN0"
            53 -> if (is_day) "RAIN" else "RAIN"
            55 -> if (is_day) "SHOWER1" else "SHOWER0"
            56 -> if (is_day) "SLEET1" else "RAIN"
            57 -> if (is_day) "SLEET1" else "SLEET0"

            61 -> if (is_day) "RAIN1" else "RAIN0"
            63 -> if (is_day) "RAIN" else "RAIN"
            65 -> if (is_day) "SHOWER1" else "SHOWER0"
            66 -> if (is_day) "SHOWER1" else "SHOWER0"
            67 -> if (is_day) "SHOWER1" else "SHOWER0"

            71 -> if (is_day) "LSNOW1" else "LSNOW0"
            73 -> if (is_day) "LSNOW" else "LSNOW"
            75 -> if (is_day) "SNOW1" else "SNOW0"
            77 -> if (is_day) "SNOW" else "SNOW"

            80 -> if (is_day) "SHOWER1" else "SHOWER0"
            81 -> if (is_day) "SHOWER1" else "SHOWER0"
            82 -> if (is_day) "SHOWER1" else "SHOWER0"

            85 -> if (is_day) "LSNOW1" else "LSNOW0"
            86 -> if (is_day) "SNOW1" else "SNOW0"

            95 -> if (is_day) "TSTORM1" else "TSTORM0"
            96 -> if (is_day) "TSHOWER1" else "TSHOWER0"
            99 -> if (is_day) "TSHOWER" else "TSHOWER"

            else -> "UNKNOWN"
        }
    }
    fun load_weather_days(list : ArrayList<Pair<Int, JSONObject>>)
    {
        for (i in 0 until 14)
            wdays[i] = null;

        var is_day = true;
        //var daily = obj.getJSONObject("daily");
        for(j in 0 until list.size) {
            val pair = list[j];
            val obj = pair.second;

            var hourly = obj.getJSONObject("hourly");
            var current = obj.getJSONObject("current");
            var time = hourly.getJSONArray("time");
            var wcode = hourly.getJSONArray("weather_code");
            var atemp = hourly.getJSONArray("apparent_temperature");
            var isd = hourly.getJSONArray("is_day");
            var vis = hourly.getJSONArray("visibility");
            //var atemp_min = daily.getJSONArray("apparent_temperature_min");
            var rain = hourly.getJSONArray("precipitation");

            is_day = current.getInt("is_day") != 0;
            current_temp = current.getDouble("apparent_temperature");

            for (i in 0 until time.length()) {
                var tm = time.getLong(i);
                var day = Date(tm * 1000);
                var greg = create_gregorian();
                greg.timeInMillis = tm*1000;
                var day_idx: Int = when (greg.get(Calendar.DAY_OF_WEEK)) {
                    Calendar.SUNDAY -> 6;
                    else -> {
                        greg.get((Calendar.DAY_OF_WEEK)) - 2;
                    }
                }
                day_idx += pair.first * 7;
                val hour_idx: Int = greg.get(Calendar.HOUR_OF_DAY);
                if (hour_idx !in 8..16)
                    continue;

                Log.println(
                    Log.DEBUG,
                    "tg",
                    "day_idx: ${day_idx}, ${greg.get(Calendar.DAY_OF_WEEK)}, ${tm}, ${day.day}"
                );

                var weather_code = try {
                    wcode.getInt(i);
                } catch(e : Exception) {0}
                //var weather_code = wcode.getInt(i);
                var temp = try {
                    atemp.getDouble(i);
                } catch(e : Exception) {0.0}
                var vi = try {
                    vis.getDouble(i);
                } catch(e : Exception) {0.0}
                //var temp_min = atemp_min.getDouble(i);
                //var temp_max = atemp_max.getDouble(i);
                var rains = try {
                    rain.getDouble(i);
                } catch(e : Exception) {0.0}
                var is_day = true;
                var bitmap: Drawable? = null;

                //if(greg.get(Calendar.DAY_OF_WEEK)==(GregorianCalendar()).get(Calendar.DAY_OF_WEEK))
                is_day = try {
                    isd.getInt(i) != 0;
                } catch(e : Exception) {true}

                if (dweather_hash[weather_code + (if (is_day) (256) else (0))] != null)
                    bitmap = dweather_hash[weather_code + (if (is_day) (256) else (0))]!!;

                if (bitmap == null) {
                    val icon: String = weather_code_to_url(weather_code, is_day)
                    val url =
                        "raw.githubusercontent.com/Grabstertv/WeatherNowIcons/refs/heads/main/SVG/${icon}.svg";
                    val aurl = URL(
                        "https", url.split("/")[0], 443, url.split("/").stream().skip(1).collect(
                            Collectors.joining("/")
                        )
                    );

                    with(aurl.openConnection() as HttpsURLConnection)
                    {
                        setRequestProperty("User-Agent", "curl/7.81.0");
                        Log.println(Log.DEBUG, "tag", "svg: ${url}, ${responseMessage}");

                        val _t = responseCode;
                        Log.println(Log.DEBUG, "lg", "code $_t for $url");

                        val line = getInputStream().bufferedReader().readText();

                        //Log.println(Log.DEBUG, "tags", "svg for $url = $line");

                        var svg = SVG.getFromString(line);
                        bitmap = PictureDrawable(svg.renderToPicture());
                        //var bm_img: Bitmap = SVg.decodeStream(getInputStream());
                        //bitmap = bm_img;
                        //Log.println(Log.DEBUG, "tag", "dw: ${bitmap}");
                        dweather_hash[weather_code + (if (is_day) (256) else (0))] = bitmap;
                    }
                    Log.println(Log.DEBUG, "tag", "weather_code: ${weather_code}, url: ${url}");
                }

                if(wdays[day_idx] == null)
                    wdays[day_idx] = weather_day();
                //wdays[day_idx].initialise();
                wdays[day_idx]!!.add_wentry(
                    weather_hour(
                        temp,
                        bitmap!!,
                        rains,
                        is_day,
                        weather_code,
                        vi,
                        greg
                    ), hour_idx
                );
                //wdays[day_idx] = weather_day(temp_min, temp_max, bitmap!!, rains, is_day,greg.get(Calendar.DAY_OF_WEEK)==(GregorianCalendar()).get(Calendar.DAY_OF_WEEK));
            }
        }
        for(i in 0 until 14) {
            if(wdays[i] == null)
                continue

            val d = when(i%7)
            {
                6 -> 1;
                else -> i + 2;
            }
            val wd = i / 7;
            val time = create_gregorian();
            time.timeInMillis = week_starts[wd]!!.timeInMillis;
            time.set(Calendar.DAY_OF_WEEK, d);
            wdays[i]!!.initialise(time.get(Calendar.DAY_OF_MONTH) == (create_gregorian()).get(Calendar.DAY_OF_MONTH), is_day, this);
        }
    }
    data class fuck_you_kotlin(var d : Double);
    fun get_long_lat_ip(long : fuck_you_kotlin, lat : fuck_you_kotlin)
    {
        Log.println(Log.DEBUG, "tg", "USING LONG_LAT_IP");
        var sb : StringBuilder = StringBuilder();
        var url = URL("https", "ipinfo.io", 443, "");
        with(url.openConnection() as HttpsURLConnection)
        {
            setRequestProperty("User-Agent", "curl/7.81.0");
            val _t = responseCode;
            Log.println(Log.DEBUG, "lg", "code $_t for ipinfo.io");
            val reader = getInputStream().bufferedReader();
            var line: String = reader.readText();
            sb.append(line);
        }
        var str_res = sb.toString();
        var json = JSONObject(str_res);

        val loc = json.getString("loc");
        val loc_s = loc.split(",");
        val longitude = loc_s[1].toDouble();
        val latitude = loc_s[0].toDouble();

        long.d = longitude;
        lat.d = latitude;
    }
    fun get_long_lat_fixed(long : fuck_you_kotlin, lat : fuck_you_kotlin) : Boolean
    {
        if(weather_locale)
            return false;
        long.d = -1.3660916585283378;
        lat.d = 50.96210550753733;
        return true;
    }
    fun get_long_lat_net(long : fuck_you_kotlin, lat : fuck_you_kotlin) : Boolean
    {
        if(checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED)
        {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION), 0);
            if(checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED)
                return false;
        }
        val lm : LocationManager = getSystemService(LOCATION_SERVICE) as LocationManager;
        var location: Location? = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
        if(location == null) {
            val s = Semaphore(0);
            fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
            fusedLocationClient!!.lastLocation.addOnSuccessListener { loc ->
                location = loc;
                s.release();
            };
            s.tryAcquire(1000, TimeUnit.MILLISECONDS);
            if(location == null)
                return false;
        }
        long.d = location.longitude;
        lat.d = location.latitude;
        return true;
    }
    fun is_connected() : Boolean
    {
        val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager;
        val nw      = cm.activeNetwork ?: return false
        val actNw = cm.getNetworkCapabilities(nw) ?: return false
        return when {
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) -> true
            else -> false
        }
    }
    fun wait_for_network()
    {
        for(i in 0 until 5)
        {
            if(is_connected())
                return;
            Thread.sleep(1000);
        }
        throw Exception("No network available");
    }
    fun load_weather(cont : () -> Unit)
    {
        // haha fuck your location settings
        var th = thread(isDaemon = true) {
            var sb : StringBuilder = StringBuilder();
            try {
                Looper.prepare();
                if(weather_cached.getAndSet(true) || !weather)
                    throw Exception("Has been cached, skip");
                var url : URL;
                var str_res : String;
                var json : JSONObject;
                var latd : fuck_you_kotlin = fuck_you_kotlin(0.0);
                var longd : fuck_you_kotlin = fuck_you_kotlin(0.0);
                var latitude : Double;
                var longitude : Double;
                wait_for_network();
                if(!get_long_lat_fixed(longd, latd))
                    if(!get_long_lat_net(longd, latd))
                        get_long_lat_ip(longd, latd);
                latitude = latd.d;
                longitude = longd.d;

                longt = longitude;
                latt = latitude;

                Log.println(Log.DEBUG, "tg", "long ${longitude}, lat ${latitude}");

                val ranges : ArrayList<Pair<Int, JSONObject>> = ArrayList();

                for(i in 0 until 2)
                {
                    val gc : GregorianCalendar = create_gregorian();
                    gc.timeInMillis = week_starts[i]!!.timeInMillis;

                    gc.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);

                    val gce = gc.clone() as GregorianCalendar;
                    gce.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);


                    val sdfm : SimpleDateFormat = SimpleDateFormat("yyyy-MM-dd")

                    val n = create_gregorian();
                    n.add(Calendar.MONTH, -2);
                    n.timeInMillis = (n.timeInMillis/1000/60/60/24)*24*60*60*1000;
                    if(gc.timeInMillis < n.timeInMillis)
                    {
                        if(n.timeInMillis < gce.timeInMillis)
                            gc.timeInMillis = (n.timeInMillis/1000/60/60/24)*24*60*60*1000;
                        else
                            continue;
                    }

                    val sbeg = sdfm.format(gc.time);

                    val nr = create_gregorian();
                    nr.add(Calendar.DATE, 14);
                    nr.timeInMillis = (nr.timeInMillis/1000/60/60/24)*24*60*60*1000;
                    if(gce.timeInMillis > nr.timeInMillis)
                    {
                        if(nr.timeInMillis > gc.timeInMillis)
                            gce.timeInMillis = nr.timeInMillis;
                        else
                            continue;
                    }

                    val send = sdfm.format(gce.time);

                    var rcode = 0;
                    var att = 3;

                    sb.clear();

                    while(att > 0) {
                        url =
                            URL("https://api.open-meteo.com/v1/forecast?latitude=${latitude}&longitude=${longitude}&hourly=weather_code,apparent_temperature,precipitation,is_day,visibility&current=is_day,apparent_temperature&timezone=GMT&timeformat=unixtime&start_date=${sbeg}&end_date=${send}");
                        Log.println(Log.DEBUG, "tg", "url: ${url.toURI()}");
                        with(url.openConnection() as HttpsURLConnection)
                        {
                            setRequestProperty("User-Agent", "curl/7.81.0");
                            val _t = responseCode;
                            rcode = _t;
                            Log.println(Log.DEBUG, "lg", "code $_t for forecast");
                            if (rcode == 200) {
                                val reader = getInputStream().bufferedReader();
                                var line: String = reader.readText();
                                sb.append(line);
                            }
                        }
                        Log.println(Log.DEBUG, "rc", "rc : $rcode");
                        if (rcode != 200) {
                            Thread.sleep(5000);
                            att--;
                            continue;
                        }
                        break;
                    }

                    if(att <= 0)
                        continue;

                    str_res = sb.toString();
                    json = JSONObject(str_res);

                    ranges.add(Pair(i, json));
                }

                load_weather_days(ranges);


                //Log.println(Log.DEBUG, "tag", "weather data: ${str_res}");
            }
            catch(e : Exception)
            {
                Log.println(Log.DEBUG, "except", "${e.printStackTrace()}");
            }
            cont();
        }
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

            load_weather(::ui_timetable_exits);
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
    fun finish_login()
    {
        init_login();

        /*

        var webview = findViewById<WebView>(R.id.web2);

        webview.settings.javaScriptEnabled = true;
        webview.settings.domStorageEnabled = true;

        webview.addJavascriptInterface(focus_inject(this), "AndroidFocusInjection");

        var url_target = "https://focus.barton.ac.uk";

        webview.webViewClient = object : WebViewClient()
        {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                if(url == null)
                    return;
                if(!url.contains("timetable"))
                    return;

                Log.println(Log.DEBUG, "dbg2", "Got ON PAGE STARTED");
                view?.evaluateJavascript("(function() {const original_fetch = window.fetch; window.fetch = async (...args) => {const [url, options] = args; const response = await original_fetch(...args); if(options && options.method && options.method == 'POST') { try {const c = response.clone(); const url = c.url; const body = await c.text(); AndroidFocusInjection.handle_post(url, body); } catch (e) {} } return response; }; } )();", null);
            }
            override fun onPageFinished(view: WebView?, url: String?)
            {
                super.onPageFinished(view, url);
                if(url == null)
                    return;
                if(url == url_target)
                    return;
                if(url.contains("timetable"))
                    return;

                var url_got = url;
                Log.println(Log.DEBUG, "dbg", url_got);
                var idx = url.indexOfLast {
                    it == '/'
                }
                if(idx < 0)
                    return;

                var url_timetable = url.subSequence(0, idx+1).toString() + "timetable";
                Log.println(Log.DEBUG, "dbg", url_timetable);

                view?.loadUrl(url_timetable);
            }
        }
        CookieManager.getInstance().setCookie(url_target, cookies);
        webview.loadUrl(url_target);*/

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
        val ws = WebStorage.getInstance();
        ws.deleteAllData();

        var url_target = "https://focus.barton.ac.uk/saml/login";

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web_view!!, true);

        val fi = focus_inject(this);

        web_view!!.addJavascriptInterface(fi, "AndroidFocusInjection");

        web_view!!.webViewClient = object : WebViewClient()
        {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                if(url == null)
                    return;
                if(!url.contains("timetable"))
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
                        view?.evaluateJavascript("(function() { document.getElementsByClassName(\"group relative flex w-full items-center justify-center gap-3 rounded-xl border border-gray-200 bg-gray-50 px-4 py-3 text-sm font-medium text-gray-700 shadow-xs transition-all duration-200 hover:border-gray-300 hover:bg-white focus:outline-none focus-visible:ring-2 focus-visible:ring-primary-500 focus-visible:ring-offset-2\")[0].click() } )();", null);
                        return;
                    }
                    else if(url.contains("accountchooser"))
                    {
                        view?.evaluateJavascript("(function() { let d = document.querySelectorAll(\"div[data-button-type='multipleChoiceIdentifier']\"); for(let i = 0; i < d.length; i++) {let div = d[i]; if(div.getAttribute(\"data-identifier\") == \"$username\") {div.click(); break;} } })();", null);
                        return;
                    }
                    else if(url.contains("confirmidentifier") || url.contains("challenge"))
                    {
                        val beg = if(url.contains("confirmidentifier")) "let buttons = document.querySelectorAll(\"button[type='button']\"); for(let i = 0; i < buttons.length; i++) { let button = buttons[i]; if(button.textContent.trim() == 'Next') button.click(); }" else "";
                        view?.evaluateJavascript("(function() { let sv = window.localStorage.getItem(\"username_password\"); if(sv != null) return; window.localStorage.setItem(\"username_password\", \"v\"); $beg function mf() { if (document.querySelector(\"input[type='password']\") && document.querySelector(\"input[type='password']\") == document.activeElement) { let sv = window.localStorage.getItem(\"username_password2\"); if(sv != null) return; window.localStorage.setItem(\"username_password2\", \"v\"); console.log(\"got passwd\"); document.querySelector(\"input[type='password']\").value += \"" + password + "\"; let buttons = document.querySelectorAll(\"button[type='button']\"); for(let i = 0; i < buttons.length; i++) { let button = buttons[i]; if(button.textContent.trim() == 'Next') button.click(); } } else { setTimeout(mf, 1000); } }; mf(); })();", null);
                        return;
                    }
                    else if(url.contains("identifier"))
                    {
                        view?.evaluateJavascript("(function() { let sv = window.localStorage.getItem(\"username_password\"); if(sv != null) return; window.localStorage.setItem(\"username_password\", \"v\"); document.querySelector(\"input[type='text']\").value += \"" + username + "\"; let buttons = document.querySelectorAll(\"button[type='button']\"); for(let i = 0; i < buttons.length; i++) { let button = buttons[i]; if(button.textContent.trim() == 'Next') button.click(); } function mf() { if (document.querySelector(\"input[type='password']\") && document.querySelector(\"input[type='password']\") == document.activeElement) { let sv = window.localStorage.getItem(\"username_password2\"); if(sv != null) return; window.localStorage.setItem(\"username_password2\", \"v\"); console.log(\"got passwd\"); document.querySelector(\"input[type='password']\").value += \"" + password + "\"; let buttons = document.querySelectorAll(\"button[type='button']\"); for(let i = 0; i < buttons.length; i++) { let button = buttons[i]; if(button.textContent.trim() == 'Next') button.click(); } } else { setTimeout(mf, 1000); } }; mf(); })();", null);
                        return;
                    }
                }
                if(!url.contains("home") || !url.contains("focus")) {
                    Log.println(Log.DEBUG, "url: ", "$url");
                    if(!url.contains("progress"))
                        return;
                    view?.evaluateJavascript("(function() { let return_val = \"\"; let return_val_2 = \"\"; const progress_data = []; try { return_val = localStorage.getItem(\"focus_inject_data_week_1\"); return_val_2 = localStorage.getItem(\"focus_inject_data_week_2\"); const s = document.querySelectorAll('table'); const hd = document.getElementsByClassName('text-xl font-semibold mb-1'); for (let i = 0; i < s.length; i++) { const sn = s[i]; const years = []; const exams = []; const grade = []; const ttg = []; const commit = []; const headers = sn.children[0]; const data = sn.children[1].children[0]; const yrs = headers.children[0]; const exms = headers.children[1]; let cyear = \"\"; let year_left = 1; let cyi = 1; for (let j = 1; j < data.childElementCount; j++) { if((--year_left) <= 0) { cyear = yrs.children[cyi].textContent.trim(); year_left = yrs.children[cyi++].colSpan; } years.push(cyear); exams.push(exms.children[j].textContent.trim()); grade.push(data.children[j].children[0].textContent.trim()); ttg.push(data.children[j].children[1].textContent.trim()); commit.push(data.children[j].children[2].textContent.trim()); } const hdr = hd[i].textContent.trim(); progress_data.push({ \"lesson\": hdr, \"years\": years, \"exams\": exams, \"grade\": grade, \"ttg\": ttg, \"commit\": commit, }); } } catch (e) { throw e; } return { 'week_1': return_val, 'week_2': return_val_2, 'progress': progress_data }; })();", object : ValueCallback<String?> {
                        override fun onReceiveValue(p0: String?) {
                            if(p0 == null)
                                return;
                            Log.println(Log.DEBUG, "p0 is", p0);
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
                        Log.println(Log.DEBUG, "onrecieve", "rec ${p0}");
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
        fcrm.get_accounts {
            if(it != null)
                load_webview_up(it.data.getString("androidx.credentials.BUNDLE_KEY_ID"), it.data.getString("androidx.credentials.BUNDLE_KEY_PASSWORD"));
            else
            {
                set_ContentView(R.layout.activity_register_password);
                val user = findViewById<EditText>(R.id.editTextTextEmailAddress);
                val pass = findViewById<EditText>(R.id.editTextTextPassword);
                val skip = findViewById<Button>(R.id.skip_button);
                skip.setOnClickListener {
                    load_webview_up(null, null);
                }
                val cont = findViewById<Button>(R.id.cont_button);
                cont.setOnClickListener {
                    var passw = pass.text.toString();
                    var usern = user.text.toString();

                    if(usern.isEmpty()) {
                        AlertDialog.Builder(this).setTitle("Invalid input")
                            .setMessage("Email length must be greater than 0")
                            .setPositiveButton(android.R.string.ok, null).show();
                        return@setOnClickListener
                    }
                    val bo = usern.endsWith("@barton.ac.uk", true);
                    if(!bo)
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
                        .setPositiveButton(android.R.string.ok, object : DialogInterface.OnClickListener {
                            override fun onClick(
                                p0: DialogInterface?,
                                p1: Int
                            ) {
                                fcrm.register_password(usern, passw);
                                load_webview_up(usern, passw);
                            }

                        }).setNegativeButton(android.R.string.cancel, null).show();
                }
            }
        }
    }
    fun cache_friend(friend: timetable_friend)
    {
        val cache_save = friend.serialise();

        unloaded.set(false);
        cache_view?.delete_of(friend.person_name);
        cache_view?.insert(cache_save);
    }
    fun continue_fcache()
    {
        ui_timetable();
    }
    fun continue_friend()
    {
        runOnUiThread {
            //Log.println(Log.DEBUG, "selction:", "${cur_selced+1} i ${spn.selectedItemPosition}");
            continue_fcache();
        }
    }
    @SuppressLint("ClickableViewAccessibility")
    fun continue_cache()
    {
        runOnUiThread {
            //update_weather_day();
            //Log.println(Log.DEBUG, "selction:", "${cur_selced+1} i ${spn.selectedItemPosition}");
            continue_fcache();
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

            Log.println(Log.DEBUG, "dbgp friend", "${week.week_day_data}")

            friend.days[week.week_day]?.interpret(week.week_day_data);
            val di = create_gregorian();
            di.timeInMillis = friend.week_starts[wid]!!.timeInMillis;
            di.set(Calendar.DAY_OF_WEEK, (i%6) + Calendar.MONDAY);
            friend.days[week.week_day]?.set_day_id(di);
        }
        friend.progress.addAll(week.progress_lessons);

        return friend;
    }
    fun load_friend_table(friend: timetable_friend)
    {
        val cli = nclear_ui.getAndSet(false);
        if(cli)
            init_nullt();
        else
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
        progresses = friend.progress;

        val greg = create_gregorian();
        greg.timeInMillis = week_starts[0]!!.timeInMillis;

        greg.set(Calendar.DAY_OF_WEEK, date.get(Calendar.DAY_OF_WEEK));
        date = greg;

        for(i in 0 until 12)
        {
            days[i] = friend.days[i];
        }
        cur_selced = friends.indexOf(friend);
        if(!cli)
        {
            ui_timetable();
            load_weather(::ui_timetable_exits);
        }
        else
            progress_update_done();
    }
    fun load_friend_week_data(data : String)
    {
        init_login();
        Log.println(Log.DEBUG, "shr", "shared text: ${data}");

        val raw_str = decompress_94(data);

        Log.println(Log.DEBUG, "shr", "Decompressed: ${raw_str}");

        try
        {
            var has_progress = false;
            val arr = raw_str.split("^");
            val vers = arr[0];
            val v = (base94.timetable_atlas[share_version]);
            if(v != vers[0]) {
                do_login();
                return;
            }
            if(vers.length > 1)
            {
                has_progress = true;
                Log.println(Log.DEBUG, "hp", "has_progress!");
                val v2 = (base94.timetable_atlas[progress_version]);
                if(v2 != vers[1]) {
                    do_login();
                    return;
                }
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
            progresses.clear();
            if(has_progress)
            {
                val pset = ArrayList<String>();
                val psetl = arr[18].split('~');
                for(i in 0 until psetl.size-1)
                    pset.add(psetl[i]);

                for(i in 19 until arr.size-1)
                {
                    val text_d = arr[i];
                    val td = focus_progress_lesson.interpret(text_d, set.toTypedArray(), pset.toTypedArray());
                    progresses.add(td);
                }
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
            for(p in progresses)
                tf.progress.add(p);

            cache_friend(tf);
            friends.add(tf);
            cur_selced = friends.size-1;

            ui_timetable();
            load_weather(::ui_timetable_exits);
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
    fun load_friend_week_nfc(intent : Intent)
    {
        intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES)?.also { rawMessages ->
            val messages: List<NdefMessage> = rawMessages.map { it as NdefMessage }

            for(i in 0 until messages.size)
            {
                val message = messages[i];
                load_friend_week_msg(message);
            }
        }
    }
    fun load_friend_week(intent : Intent)
    {
        val url = intent.data;
        Log.println(Log.DEBUG, "tagg", "url: $url");
        val ois = contentResolver.openInputStream(url!!);
        val data = ois!!.bufferedReader().readText();
        ois.close();
        load_friend_week_data(data);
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val ir = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if(ir?.contents != null && data?.action?.contains("zxing") == true)
        {
            load_friend_week_data(ir.contents);
        }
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
    fun set_ContentView(res : Int)
    {
        setContentView(res);
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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

        weather = shared_prefs?.getBoolean("weather_enabled", true)!!;
        cur_weather = weather;
        hide_friends = shared_prefs?.getBoolean("hide_friends", false)!!;
        share_progress = shared_prefs?.getBoolean("share_progress", false)!!;
        weather_locale = shared_prefs?.getBoolean("weather_locale", false)!!;
        cur_weather_locale = weather_locale;
        visibile_busses = shared_prefs?.getBoolean("visibile_busses", true)!!;
        transit_refresh = shared_prefs?.getInt("transit_refresh", 30)!!;

        bus_stopped.drainPermits();
        bus_stopped.tryAcquire();

        val str = base94.encode(byteArrayOf(0x80.toByte(), 0x74, 0x96.toByte(), 0x32));
        Log.println(Log.DEBUG, "val : ${str}", "hmm");

        val str2 = base94.encode(byteArrayOf(0x70.toByte(), 0x74, 0x96.toByte(), 0x32));
        Log.println(Log.DEBUG, "val : ${str2}", "hmm");

        val bin = base94.decode("}bcY<");
        Log.println(Log.DEBUG, "hm?", "res : ${bin.joinToString()}");

        val bin2 = base94.decode("]zQ09");
        Log.println(Log.DEBUG, "hm?", "res : ${bin2.joinToString()}");

        // PLEASE BE FUCKING FALSE
        nclear_ui.set(false);

        alive_sem.drainPermits();
        alive_sem.tryAcquire();

        bus_data.drainPermits();
        bus_data.tryAcquire();

        news_sem.drainPermits();
        news_sem.tryAcquire();

        flash_sem.drainPermits();
        flash_sem.tryAcquire();

        cache_view?.all_flashcards?.observe(this, flash_observer);
        cache_view?.all_stops?.observe(this, stop_observer);
        cache_view?.all_articles?.observe(this, article_observer);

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