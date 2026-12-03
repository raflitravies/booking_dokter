package com.example.medicare.activities.patient;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.example.medicare.database.Models;
import com.example.medicare.ui.QrDrawable;
import com.example.medicare.utils.BaseActivity;
import com.example.medicare.utils.Ui;
import com.example.medicare.utils.Util;
import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;

public class PaymentActivity extends BaseActivity {
    private boolean flow;
    private int bookingId;
    private Uri proofUri;
    private TextView tvProof;

    private final ActivityResultLauncher<String> picker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    proofUri = uri;
                    if (tvProof != null) tvProof.setText("Proof photo selected");
                }
            });

    private void leave() {
        leave(false);
    }

    private void leave(boolean sent) {
        if (flow) {
            Intent i = new Intent(this, sent ? SuccessActivity.class : HistoryActivity.class);
            i.putExtra("from_booking", true);
            i.putExtra("booking_id", bookingId);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        }
        finish();
    }

    private String saveProof(Uri uri) {
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            InputStream in = getContentResolver().openInputStream(uri);
            BitmapFactory.decodeStream(in, null, o);
            if (in != null) in.close();

            int sample = 1;
            while (Math.max(o.outWidth, o.outHeight) / sample > 1280) sample *= 2;
            BitmapFactory.Options o2 = new BitmapFactory.Options();
            o2.inSampleSize = sample;
            in = getContentResolver().openInputStream(uri);
            Bitmap bm = BitmapFactory.decodeStream(in, null, o2);
            if (in != null) in.close();
            if (bm == null) return "";

            File f = new File(getFilesDir(), "proof_" + bookingId + ".jpg");
            FileOutputStream out = new FileOutputStream(f);
            bm.compress(Bitmap.CompressFormat.JPEG, 80, out);
            out.close();
            return f.getAbsolutePath();
        } catch (Exception e) {
            return "";
        }
    }

    @Override
    protected void onCreate(Bundle bn) {
        super.onCreate(bn);
        if (!requireLogin()) return;
        bookingId = getIntent().getIntExtra("booking_id", -1);
        flow = getIntent().hasExtra("doctor_id");
        final Models.Booking b = db.getBooking(bookingId);
        if (b == null || !b.onlinePay()) {
            finish();
            return;
        }
        Models.Doctor d = db.getDoctor(b.doctorId);
        int fee = b.fee > 0 ? b.fee : (d != null ? d.fee : 0);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                leave();
            }
        });
        page("MediCare", "Payment", null, -1);

        if (android.os.Build.VERSION.SDK_INT >= 33
                && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        }

        final boolean unpaid = "Unpaid".equals(b.payStatus);
        boolean wallet = b.payment.startsWith("General (E-Wallet");
        String key = wallet ? "E-Wallet " : "Virtual Account ";
        int s = b.payment.indexOf(key) + key.length();
        int e = b.payment.indexOf(" - ", s);
        String prov = (s >= key.length() && e > s) ? b.payment.substring(s, e) : (wallet ? "E-Wallet" : "Bank");

        LinearLayout c = Ui.card(this);
        c.setGravity(Gravity.CENTER_HORIZONTAL);
        c.addView(Ui.tv(this, "Total Payment", 13, Ui.SEC, false));
        TextView amt = Ui.tv(this, Util.rupiah(fee), 26, 0xFF2F6FDB, true);
        amt.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 2, 0, 6));
        c.addView(amt);

        if (unpaid && b.payDeadline > 0) {
            TextView dl = Ui.tv(this, "Pay before " + new SimpleDateFormat("HH:mm, d MMM", Util.EN).format(new Date(b.payDeadline))
                    + ". Unpaid bookings are cancelled automatically.", 12, Ui.ETX, true);
            dl.setGravity(Gravity.CENTER);
            dl.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 0, 0, 10));
            c.addView(dl);
        }

        if ("Expired".equals(b.payStatus)) {
            c.addView(Ui.tv(this, "Payment time expired. This booking was cancelled.", 14, Ui.TX, true));
        } else if (wallet) {
            c.addView(Ui.tv(this, "Scan this QR with " + prov, 15, Ui.TX, true));
            ImageView qr = new ImageView(this);
            qr.setImageDrawable(new QrDrawable(b.id));
            qr.setBackground(Ui.stroke(this, Ui.WHITE, Ui.CARD_LINE, 12));
            qr.setPadding(Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8));
            qr.setLayoutParams(Ui.lp(this, 220, 220, 0, 12, 0, 8));
            c.addView(qr);
        } else {
            String[][] codes = {{"BCA", "39358"}, {"Mandiri", "88908"}, {"BNI", "8808"}, {"BRI", "26215"}};
            String code = "8808";
            for (String[] x : codes) {
                if (x[0].equals(prov)) code = x[1];
            }
            Random r = new Random(b.id * 7919L + 13);
            StringBuilder sb = new StringBuilder(code);
            for (int i = 0; i < 10; i++) sb.append(r.nextInt(10));
            final String va = sb.toString();

            c.addView(Ui.tv(this, prov + " Virtual Account", 15, Ui.TX, true));
            TextView num = Ui.tv(this, va, 22, Ui.PD, true);
            num.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 12, 0, 8));
            c.addView(num);

            MaterialButton cp = Ui.btn(this, "Copy Number", 4);
            cp.setOnClickListener(v -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText("va", va));
                toast("Number copied");
            });
            c.addView(cp);
        }

        TextView sim = Ui.tv(this, "Simulation only, no real payment is made.", 11, Ui.SEC, false);
        sim.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 8, 0, 0));
        c.addView(sim);
        content.addView(c);

        LinearLayout st = Ui.card(this);
        st.addView(Ui.tv(this, "Payment Status", 13, Ui.SEC, false));
        st.addView(Ui.tv(this, b.payStatus, 16, Ui.TX, true));
        String note = "Waiting Verification".equals(b.payStatus) ? "Payment sent. Waiting for admin to verify it."
                : "Paid".equals(b.payStatus) ? "Payment verified by admin."
                  : "Expired".equals(b.payStatus) ? "You can make a new booking if you still want this session."
                    : unpaid ? "After paying, fill in the sender name and tap \"I Have Paid\". The admin will check it and contact you at " + b.contactPhone() + "."
                      : "";
        if (unpaid && !b.payNote.isEmpty()) {
            note = "Payment rejected by admin: " + b.payNote + ". Please pay again and send a new proof.\n" + note;
        }
        if (!note.isEmpty()) {
            TextView nt = Ui.tv(this, note, 12, Ui.SEC, false);
            nt.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 4, 0, 0));
            st.addView(nt);
        }
        content.addView(st);

        final EditText etSender;
        if (unpaid) {
            LinearLayout pf = Ui.card(this);
            pf.addView(Ui.tv(this, "Payment Proof", 15, Ui.TX, true));
            TextView l1 = Ui.tv(this, "Sender name (account / e-wallet name)", 12, Ui.SEC, false);
            l1.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 8, 0, 0));
            pf.addView(l1);

            etSender = Ui.input(this, "Name of the sender", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PERSON_NAME);
            pf.addView(etSender);

            MaterialButton pick = Ui.btn(this, "Attach Proof Photo (optional)", 4);
            pick.setOnClickListener(v -> picker.launch("image/*"));
            pf.addView(pick);

            tvProof = Ui.tv(this, "No photo selected", 12, Ui.SEC, false);
            tvProof.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 2, 4, 0, 0));
            pf.addView(tvProof);
            content.addView(pf);
        } else {
            etSender = null;
        }

        if (unpaid) {
            MaterialButton paid = Ui.btn(this, "I Have Paid", 0);
            paid.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 14, 0, 4));
            paid.setOnClickListener(v -> {
                String sender = etSender.getText().toString().trim();
                if (sender.length() < 3) {
                    toast("Enter the sender name first");
                    return;
                }
                String path = proofUri != null ? saveProof(proofUri) : "";
                boolean ok = db.markPaymentSent(bookingId, sender, path);
                if (!ok) toast("Payment time has expired, booking cancelled");
                leave(ok);
            });
            content.addView(paid);
        }

        MaterialButton later = Ui.btn(this, unpaid ? "Pay Later" : "Back", 1);
        later.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 6, 0, 8));
        later.setOnClickListener(v -> leave());
        content.addView(later);
    }
}