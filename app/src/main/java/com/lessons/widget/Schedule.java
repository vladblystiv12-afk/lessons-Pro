package com.lessons.widget;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

class Schedule {
    static String[][] T = new String[8][];
    static String[][] D = new String[7][];
    static final String[] DN = {"Нд","Пн","Вт","Ср","Чт","Пт","Сб"};
    static final String[] DEF_T = {"9:00-9:45","9:55-10:40","11:00-11:45","12:05-12:50","13:10-13:55","14:05-14:50","15:00-15:45","16:00-16:45"};
    static final String[] DEF_D = {"",
        "Алгебра|51;Нім. мова|54;Біологія|57;Укр. мова|51;Фізика|63;Географія|62;Зарубіжна літ.|58",
        "Інформатика|46/27;Хімія|65;Фізкультура|;Англ. мова|63;Геометрія|51;Історія|53;Навч. разом|57",
        "Нім. мова|63;Алгебра|51;Укр. мова|51;Геом./Алгебра|51;Історія|53;Укр. література|51;Технології|33;Фізкультура|",
        "Укр. мова|35;Хімія|65;Геометрія|51;Англ. мова|63;Еврика / Англ.|51 / 63;Біологія|57;Географія|62",
        "Укр. література|41;Фізика|54;Алгебра|51;Історія / Інформ.|53 / 46/27;Англ. мова|63;Мистецтво|53;Фізкультура|", ""};
    static final String[][] INFO = {
        {"Алгебра","➗","#c0562b"},{"Нім. мова","🇩🇪","#b8860b"},{"Біологія","🧬","#2e8b57"},{"Укр. мова","📝","#2f6fb5"},
        {"Фізика","⚛️","#6a4fc4"},{"Географія","🌍","#2a8a8a"},{"Зарубіжна літ.","📚","#a64a7a"},{"Інформатика","💻","#3b5bdb"},
        {"Хімія","🧪","#3f9142"},{"Фізкультура","⚽","#d9480f"},{"Англ. мова","🇬🇧","#c2255c"},{"Геометрія","📐","#b5651d"},
        {"Історія","🏛️","#b36b12"},{"Навч. разом","🤝","#5c7080"},{"Геом./Алгебра","📐","#b5651d"},{"Укр. література","📖","#1c7ed6"},
        {"Технології","🛠️","#7a6a53"},{"Еврика / Англ.","💡","#e8a317"},{"Мистецтво","🎨","#d6336c"},{"Історія / Інформ.","🏛️","#b36b12"}};

    static void load(Context c) {
        SharedPreferences p = c.getSharedPreferences("p", 0);
        String[] t = p.getString("tt", String.join(",", DEF_T)).split(",");
        for (int i = 0; i < 8; i++) {
            String[] q = (i < t.length ? t[i] : DEF_T[i]).split("-");
            T[i] = q.length == 2 ? q : DEF_T[i].split("-");
        }
        for (int d = 1; d <= 5; d++) {
            String s = p.getString("d" + d, DEF_D[d]);
            D[d] = s.isEmpty() ? null : s.split(";");
        }
    }

    static String[] info(String n) {
        for (String[] r : INFO) if (r[0].equals(n)) return r;
        int h = Math.abs(n.hashCode()) % 360;
        return new String[]{n, "📘", String.format("#%06X", 0xFFFFFF & Color.HSVToColor(new float[]{h, 0.55f, 0.55f}))};
    }

    static String emoji(String[] x) { return x.length > 2 && !x[2].isEmpty() ? x[2] : info(x[0])[1]; }
    static String room(String[] x) { return x.length > 1 ? x[1] : ""; }
}
