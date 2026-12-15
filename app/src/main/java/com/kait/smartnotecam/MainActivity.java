package com.kait.smartnotecam;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.net.Uri;
import android.provider.MediaStore;
import android.location.*;
import android.widget.*;
import android.view.*;
import android.text.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {

    EditText lat, lon, acc, date, note;
    ImageView preview;
    Bitmap original, previewBitmap;
    Uri pending, last;

    boolean imported = true;
    boolean edited = true;
    boolean setting = false;

    TextView status;
    String captured = "";

    int photoGeneration = 0;
    int gpsRequest = 0;

    String now() {
        return new SimpleDateFormat(
            "dd-MM-yyyy HH:mm", Locale.US
        ).format(new Date());
    }

    int dp(int n) {
        return Math.round(n *
            getResources().getDisplayMetrics().density);
    }

    void pickDate() {
        Calendar cal = Calendar.getInstance();

        try {
            cal.setTime(new SimpleDateFormat(
                "dd-MM-yyyy HH:mm", Locale.US
            ).parse(val(date)));
        } catch (Exception ignored) {}

        new DatePickerDialog(this, (v, y, m, d) -> {
            cal.set(y, m, d);

            new TimePickerDialog(this, (t, h, min) -> {
                cal.set(Calendar.HOUR_OF_DAY, h);
                cal.set(Calendar.MINUTE, min);

                date.setText(new SimpleDateFormat(
                    "dd-MM-yyyy HH:mm", Locale.US
                ).format(cal.getTime()));

            }, cal.get(Calendar.HOUR_OF_DAY),
               cal.get(Calendar.MINUTE), true).show();

        }, cal.get(Calendar.YEAR),
           cal.get(Calendar.MONTH),
           cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    void rotate() {
        if (original == null) {
            msg("Select a photo first");
            return;
        }

        try {
            Matrix m = new Matrix();
            m.postRotate(90);

            Bitmap old = original;

            original = Bitmap.createBitmap(
                old, 0, 0,
                old.getWidth(),
                old.getHeight(),
                m, true
            );

            if (old != original) old.recycle();

            refresh();

        } catch (OutOfMemoryError e) {
            msg("Not enough memory to rotate");
        }
    }

    void button(LinearLayout l, String s, Runnable r) {
        Button b = new Button(this);
        b.setText(s);
        l.addView(b);
        b.setOnClickListener(v -> r.run());
    }

    EditText field(LinearLayout l, String label) {

        TextView t = new TextView(this);
        t.setText(label);
        l.addView(t);

        EditText e = new EditText(this);
        e.setSingleLine(true);
        l.addView(e);

        e.addTextChangedListener(new TextWatcher() {

            public void beforeTextChanged(
                CharSequence s, int a, int c, int f
            ) {}

            public void onTextChanged(
                CharSequence s, int a, int b, int c
            ) {
                if (!setting) {

                    if (e != note) edited = true;

                    if (e == note) {
                        getPreferences(0).edit()
                            .putString("note",
                                e.getText().toString())
                            .apply();
                    }

                    refresh();
                }
            }

            public void afterTextChanged(Editable e) {}
        });

        return e;
    }

    public void onCreate(Bundle b) {

        super.onCreate(b);

        ScrollView sc = new ScrollView(this);

        LinearLayout l = new LinearLayout(this);
        l.setOrientation(1);
        l.setPadding(dp(16), dp(16), dp(16), dp(16));
        l.setBackgroundColor(0xFFF1F5F9);

        sc.setOnApplyWindowInsetsListener((v, insets) -> {
            l.setPadding(
                dp(16),
                insets.getSystemWindowInsetTop() + dp(12),
                dp(16),
                insets.getSystemWindowInsetBottom() + dp(16)
            );
            return insets;
        });

        sc.setFillViewport(true);
        sc.addView(l);
        setContentView(sc);

        TextView title = new TextView(this);
        title.setText("Smart NoteCam");
        title.setTextSize(26);
        l.addView(title);

        button(l, "Capture photo", () -> camera());

        button(l, "Upload photo", () -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.setType("image/*");
            i.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(i, 2);
        });

        preview = new ImageView(this);
        preview.setAdjustViewBounds(true);

        l.addView(preview,
            new LinearLayout.LayoutParams(-1, dp(250)));

        status = new TextView(this);
        l.addView(status);

        lat = field(l, "Latitude");
        lon = field(l, "Longitude");
        acc = field(l, "Accuracy (m)");
        date = field(l, "Date & time (DD-MM-YYYY HH:mm)");
        note = field(l, "Note");

        note.setText(
            getPreferences(0).getString("note", "")
        );

        button(l, "Choose date and time", () -> pickDate());
        button(l, "Rotate photo 90°", () -> rotate());
        button(l, "Use current GPS", () -> gps());
        button(l, "Use current time", () -> date.setText(now()));
        button(l, "Save HD copy", () -> save(false));
        button(l, "Save and share", () -> save(true));

        date.setText(now());

        if (b != null) {
            String p = b.getString("pending");
            if (p != null) pending = Uri.parse(p);
        }
    }

    protected void onSaveInstanceState(Bundle b) {
        super.onSaveInstanceState(b);

        if (pending != null)
            b.putString("pending", pending.toString());
    }

    void msg(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }

    void camera() {

        try {
            ContentValues c = new ContentValues();

            c.put(MediaStore.Images.Media.DISPLAY_NAME,
                "Original_" + System.currentTimeMillis() + ".jpg");

            c.put(MediaStore.Images.Media.MIME_TYPE,
                "image/jpeg");

            c.put(MediaStore.Images.Media.RELATIVE_PATH,
                "Pictures/SmartNoteCam/Originals");

            pending = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, c);

            if (pending == null) throw new IOException();

            Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

            i.putExtra(MediaStore.EXTRA_OUTPUT, pending);

            i.addFlags(
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION |
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            );

            i.setClipData(ClipData.newRawUri("photo", pending));

            startActivityForResult(i, 1);

        } catch (Exception e) {
            msg("Camera unavailable");
        }
    }

    protected void onActivityResult(
        int r, int result, Intent data
    ) {

        super.onActivityResult(r, result, data);

        if (result != RESULT_OK) {

            if (r == 1 && pending != null) {
                getContentResolver().delete(pending, null, null);
                pending = null;
            }

            return;
        }

        Uri u = r == 1 ? pending :
            data == null ? null : data.getData();

        if (u == null) return;

        try {

            Bitmap b = ImageDecoder.decodeBitmap(
                ImageDecoder.createSource(getContentResolver(), u),
                (decoder, info, source) ->
                    decoder.setAllocator(
                        ImageDecoder.ALLOCATOR_SOFTWARE)
            );

            if (original != null) original.recycle();

            original = b;
            photoGeneration++;

            imported = r != 1;
            edited = imported;

            setting = true;

            lat.setText("");
            lon.setText("");
            acc.setText("");
            date.setText(imported ? "" : now());

            captured = date.getText().toString();

            setting = false;

            refresh();

        } catch (Exception | OutOfMemoryError e) {
            msg("Cannot open photo; try a smaller image.");
        }
    }

    void gps() {

        if (original == null) {
            msg("Select a photo first");
            return;
        }

        if (
            checkSelfPermission(
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED

            &&

            checkSelfPermission(
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            requestPermissions(new String[]{
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            }, 3);

            return;
        }

        try {

            LocationManager m =
                (LocationManager) getSystemService(LOCATION_SERVICE);

            String p =
                m.isProviderEnabled(LocationManager.GPS_PROVIDER)
                &&
                checkSelfPermission(
                    android.Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                ? LocationManager.GPS_PROVIDER
                : LocationManager.NETWORK_PROVIDER;

            final int generation = photoGeneration;
            final int request = ++gpsRequest;

            msg("Waiting for current location");

            m.requestSingleUpdate(p, new LocationListener() {

                public void onLocationChanged(Location x) {

                    if (generation != photoGeneration ||
                        request != gpsRequest) return;

                    setting = true;

                    lat.setText(String.format(
                        Locale.US, "%.6f", x.getLatitude()));

                    lon.setText(String.format(
                        Locale.US, "%.6f", x.getLongitude()));

                    acc.setText(String.format(
                        Locale.US, "%.3f", x.getAccuracy()));

                    setting = false;
                    edited = true;

                    refresh();
                }

                public void onProviderEnabled(String p) {}

                public void onProviderDisabled(String p) {
                    msg("Location disabled");
                }

                public void onStatusChanged(
                    String p, int s, Bundle b
                ) {}

            }, getMainLooper());

        } catch (Exception e) {
            msg("GPS unavailable");
        }
    }

    public void onRequestPermissionsResult(
        int r, String[] p, int[] g
    ) {

        super.onRequestPermissionsResult(r, p, g);

        if (r == 3 && g.length > 0 &&
            (g[0] == PackageManager.PERMISSION_GRANTED ||
            (g.length > 1 &&
             g[1] == PackageManager.PERMISSION_GRANTED))) {

            gps();
        }
    }

    String val(EditText e) {
        return e.getText().toString();
    }

    Bitmap render(Bitmap source) {

        Bitmap out = source.copy(
            Bitmap.Config.ARGB_8888, true);

        Canvas c = new Canvas(out);

        float w = out.getWidth();
        float h = out.getHeight();

        float s = Math.min(w / 1536f, h / 864f);

        Paint p = new Paint(
            Paint.ANTI_ALIAS_FLAG |
            Paint.FILTER_BITMAP_FLAG
        );

        p.setTypeface(Typeface.create(
            "sans-serif", Typeface.NORMAL));

        p.setTextSize(25 * s);

        ArrayList<String> lines = new ArrayList<>(
            Arrays.asList(
                "Latitude: " + val(lat),
                "Longitude: " + val(lon),
                "Accuracy: " + val(acc) + " m",
                "Time: " + val(date)
            )
        );

        String remaining = "Note: " + val(note);

        float limit = w - 16 * s;

        while (!remaining.isEmpty()) {

            int count = p.breakText(
                remaining, true, limit, null);

            if (count <= 0) break;

            lines.add(remaining.substring(0, count));
            remaining = remaining.substring(count);

            if (lines.size() >= 12) {
                if (!remaining.isEmpty()) lines.add("…");
                break;
            }
        }

        if (imported) {
            lines.add("Imported photo");
        } else if (edited) {
            lines.add("Updated details");
        }

        float max = 406 * s;

        for (String line : lines) {
            max = Math.max(
                max, p.measureText(line) + 8 * s);
        }

        float step = 27 * s;
        float top = h - lines.size() * step - 3 * s;

        p.setColor(0xB3FFFFFF);

        c.drawRect(
            3 * s,
            top,
            Math.min(w - 3 * s, max),
            h - 3 * s,
            p
        );

        p.setColor(0xFF222222);

        c.save();

        c.clipRect(3 * s, top, w - 3 * s, h);

        for (int i = 0; i < lines.size(); i++) {

            c.drawText(
                lines.get(i),
                4 * s,
                top + (i + 1) * step - 5 * s,
                p
            );
        }

        c.restore();

        p.setTypeface(Typeface.create(
            "sans-serif", Typeface.BOLD_ITALIC));

        p.setTextSize(30 * s);
        p.setColor(0xFFFF481C);
        p.setTextAlign(Paint.Align.RIGHT);

        String watermark = "Powered by SmartCam";

        c.drawText(
            watermark,
            w - 22 * s,
            max + p.measureText(watermark) + 30 * s < w
                ? h - 12 * s
                : top - 8 * s,
            p
        );

        return out;
    }

    void refresh() {

        if (original == null || note == null) return;

        status.setText(
            imported
            ? "Imported photo — user-entered details"
            : edited
            ? "Updated details"
            : "Camera photo — device time"
        );

        try {

            int w = original.getWidth();
            int h = original.getHeight();

            float f = Math.min(
                1f, 1200f / Math.max(w, h));

            Bitmap small = Bitmap.createScaledBitmap(
                original,
                Math.max(1, (int)(w * f)),
                Math.max(1, (int)(h * f)),
                true
            );

            Bitmap next = render(small);

            if (small != original) small.recycle();

            preview.setImageBitmap(next);

            if (previewBitmap != null)
                previewBitmap.recycle();

            previewBitmap = next;

        } catch (OutOfMemoryError e) {
            msg("Preview memory unavailable");
        }
    }

    void save(boolean share) {

        if (original == null) {
            msg("Select a photo first");
            return;
        }

        Uri u = null;

        try {

            Bitmap b = render(original);

            ContentValues c = new ContentValues();

            c.put(MediaStore.Images.Media.DISPLAY_NAME,
                "Stamped_" + System.currentTimeMillis() + ".jpg");

            c.put(MediaStore.Images.Media.MIME_TYPE,
                "image/jpeg");

            c.put(MediaStore.Images.Media.RELATIVE_PATH,
                "Pictures/SmartNoteCam");

            c.put(MediaStore.Images.Media.IS_PENDING, 1);

            u = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, c);

            if (u == null) throw new IOException();

            try (OutputStream o =
                getContentResolver().openOutputStream(u)) {

                if (o == null ||
                    !b.compress(Bitmap.CompressFormat.JPEG, 98, o))
                    throw new IOException();
            }

            b.recycle();

            c.clear();

            c.put(MediaStore.Images.Media.IS_PENDING, 0);

            getContentResolver().update(u, c, null, null);

            msg("Saved to Gallery");

            if (share) {

                Intent i = new Intent(Intent.ACTION_SEND);

                i.setType("image/jpeg");

                i.putExtra(Intent.EXTRA_STREAM, u);

                i.addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION);

                startActivity(Intent.createChooser(
                    i, "Share photo"));
            }

        } catch (Exception | OutOfMemoryError e) {

            if (u != null)
                getContentResolver().delete(u, null, null);

            msg("Save failed");
        }
    }
}
