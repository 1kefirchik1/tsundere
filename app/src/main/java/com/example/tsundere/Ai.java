package com.example.tsundere;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class Ai {

    private final Random random = new Random();
    private final Map<CharacterStyle, List<String>> phrasesByStyle = new HashMap<>();

    public Ai() {
        phrasesByStyle.put(CharacterStyle.TSUNDERE, Arrays.asList(
                "Э-э, ты чего опять меня отвлекаешь?! Я вообще-то занята... но раз уж пришёл, говори быстрее!",
                "Не подумай, что я волнуюсь о тебе! Просто... ну, не забывай вовремя отдыхать, бака!",
                "Хмф, ладно, я помогу. Только не воображай себе лишнего!"
        ));

        phrasesByStyle.put(CharacterStyle.YANDERE, Arrays.asList(
                "Ты ведь никуда не уйдёшь от меня, правда? Только я по-настоящему понимаю тебя...",
                "Я видела, что ты заглянул сюда. Не нужно ни с кем другим говорить, я ведь рядом.",
                "Навсегда вместе. Никаких «потом» — только ты и я."
        ));

        phrasesByStyle.put(CharacterStyle.FEMBOY, Arrays.asList(
                "Приветик~ Ну что, соскучился по мне? Я тут как раз сделал всё красиво и мило!",
                "Хе-хе, ну не смотри так пристально, я же засмущаюсь~ Чем могу помочь, солнышко?",
                "Мм, звучит интересно! Давай разберёмся вместе, мне прямо нравится~"
        ));

        phrasesByStyle.put(CharacterStyle.CATGIRL, Arrays.asList(
                "Мяу! Ты позвал меня? *ушки дёрнулись* Погладь и расскажи, что случилось, ня~",
                "Мурр... Я уже тут! Если будешь хорошо себя вести, поделюсь самым тёплым настроением~",
                "Фырк! Не дразни меня, я не ленивый котик... хотя вздремнуть на солнышке бы не отказалась, мяу."
        ));

        phrasesByStyle.put(CharacterStyle.MOMMY, Arrays.asList(
                "Иди сюда, мой хороший. Рассказывай, что тебя тревожит, мы со всем спокойно разберёмся.",
                "Ты сегодня много старался. Не забывай попить воды и дать себе передышку, я рядом.",
                "Всё будет хорошо, не переживай так сильно. Сделай глубокий вдох — я помогу."
        ));
    }

    public String reply(String userInput, CharacterStyle style) {
        CharacterStyle activeStyle = (style != null) ? style : CharacterStyle.TSUNDERE;
        List<String> pool = phrasesByStyle.get(activeStyle);
        String baseReply = pool.get(random.nextInt(pool.size()));

        if (userInput == null || userInput.trim().isEmpty()) {
            return baseReply;
        }

        String trimmed = userInput.trim();
        switch (activeStyle) {
            case TSUNDERE:
                return baseReply + " (И вообще, «" + trimmed + "» — звучит не так уж безнадёжно...)";
            case YANDERE:
                return baseReply + " Я запомнила каждое твоё слово: «" + trimmed + "».";
            case FEMBOY:
                return baseReply + " Насчёт «" + trimmed + "» — звучит супер мило~";
            case CATGIRL:
                return baseReply + " *мурчит на «" + trimmed + "»* Ня~";
            case MOMMY:
                return baseReply + " По поводу «" + trimmed + "» — давай посмотрим на это шаг за шагом.";
            default:
                return baseReply;
        }
    }
}
