package com.example.medicare;

import java.util.ArrayList;
import java.util.List;

public class Models {
    public static class Doctor {
        public int id, fee, quotaMax, quotaUsed, reviews, exp;
        public double rating;
        public String name, spec, poli, rs;
        public String gender = "L";
        public boolean active;
        public List<String> slots = new ArrayList<>();
        public boolean full() { return quotaUsed >= quotaMax; }
    }

    public static class Booking {
        public int id, userId, doctorId, pain, age;
        public String doctorName, spec, rs, date, time, patient, visit, symptoms, payment, status, gender;
        public String doctorGender = "L";
        public String payStatus = "", payPhone = "", userPhone = "", paySender = "", payProof = "";
        public long payDeadline;
        public int fee;
        public String payNote = "";

        public boolean onlinePay() {
            return payment != null && (payment.startsWith("General (E-Wallet") || payment.startsWith("General (Virtual Account"));
        }
        public String contactPhone() {
            if (payPhone != null && !payPhone.isEmpty()) return payPhone;
            return userPhone != null && !userPhone.isEmpty() ? userPhone : "-";
        }
    }

    public static class Notif {
        public int id;
        public String text;
        public long ts;
        public boolean read;
    }

    public static class User {
        public int id, age;
        public String name, email, phone, gender, blood, role;
    }
}
