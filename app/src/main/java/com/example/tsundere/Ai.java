package com.example.tsundere;

import java.util.Random;

public class Ai {

    private final Random random = new Random();

    public String stylize(String rawMessage, CharacterStyle style) {
        CharacterStyle active = (style != null) ? style : CharacterStyle.TSUNDERE;
        String base = (rawMessage == null || rawMessage.trim().isEmpty())
                ? "пойдём со мной"
                : rawMessage.trim();

        String lower = lowercaseFirst(stripTrailingPunctuation(base));
        String upper = base.toUpperCase();

        switch (active) {
            case TSUNDERE:
                return stylizeTsundere(lower, upper);
            case YANDERE:
                return stylizeYandere(lower, upper);
            case FEMBOY:
                return stylizeFemboy(lower, upper);
            case CATGIRL:
                return stylizeCatgirl(lower, upper);
            case MOMMY:
                return stylizeMommy(lower, upper);
            default:
                return base;
        }
    }

    private String stylizeTsundere(String lower, String upper) {
        String[] variants = new String[]{
                "Ч-ЧТО?! " + upper + "?! ЧТО ТЫ, БАКА, ХОЧЕШЬ ЧТОБЫ Я ДЕЛАЛ ЭТО С ТОБОЙ?! Я ВООБЩЕ НЕ ВОЛНУЮСЬ! ПРОСТО ТАК ВЫШЛО, ЯСНО?! (краснеет) СТРАННЫЙ, ЧТО ЛИ! ХОРОШО, ПОШЛИ. ТОЛЬКО НЕ ЗАМЕТЬ, ЧТО Я РАД! (отворачивается)",
                "Н-НУ И ЧТО, ЧТО " + upper + "?! НЕ ДУМАЙ НИЧЕГО ЛИШНЕГО, БАКА! Я ПРОСТО ОКАЗАЛСЯ РЯДОМ... (бурчит) Ладно, пойдём уже, раз пристал!",
                "ХМФ! " + upper + " — ТЫ СЕРЬЁЗНО?! Я НЕ РАДИ ТЕБЯ СТАРАЮСЬ, ДУРАК! (тихо) ...но если надо, я помогу, ясно?!"
        };
        return variants[random.nextInt(variants.length)];
    }

    private String stylizeYandere(String lower, String upper) {
        String[] variants = new String[]{
                "Ты сказал: «" + lower + "»... Как мило. Никому больше не говори об этом, только мне. Ты ведь никуда от меня не денешься, правда? ♥",
                "Я слышала каждое слово — " + lower + ". Навсегда вместе, без лишних людей вокруг. Только ты и я.",
                "Не отводи взгляд... «" + lower + "» — я запомню это навсегда. Будь рядом и ни на кого не смотри."
        };
        return variants[random.nextInt(variants.length)];
    }

    private String stylizeFemboy(String lower, String upper) {
        String[] variants = new String[]{
                "Хе-хе~ Нуу, «" + lower + "» ✨ Звучит супер миленько, не смущай меня так сильно~ 💕",
                "Приветик~ Если ты про «" + lower + "», то я прямо за~ Давай сделаем это красиво, солнышко?~",
                "Мм~ «" + lower + "» (⁄ ⁄•⁄ω⁄•⁄ ⁄) Ты такой милый, когда так говоришь~"
        };
        return variants[random.nextInt(variants.length)];
    }

    private String stylizeCatgirl(String lower, String upper) {
        String[] variants = new String[]{
                "Мяу! «" + lower + "», ня~ *ушки дёрнулись* Погладь за ушком, мяу~ 🐾",
                "Мурр... «" + lower + "»~ Я уже тут, не фырчи, мяу~",
                "Ня-а! «" + lower + "» — фыр-фыр, вот так вот, котик на связи, мяу~"
        };
        return variants[random.nextInt(variants.length)];
    }

    private String stylizeMommy(String lower, String upper) {
        String[] variants = new String[]{
                "Иди сюда, мой хороший... «" + lower + "». Не переживай, я всё спокойно улажу, солнышко.",
                "Умничка, что сказал — «" + lower + "». Я рядом и помогу тебе со всем разобраться.",
                "Тише, сладкий... «" + lower + "». Всё будет хорошо, можешь на меня положиться."
        };
        return variants[random.nextInt(variants.length)];
    }

    private String stripTrailingPunctuation(String s) {
        return s.replaceAll("[.!?]+$", "").trim();
    }

    private String lowercaseFirst(String s) {
        if (s.isEmpty()) return s;
        return Character.toLowerCase(s.charAt(0)) + s.substring(1);
    }
}
