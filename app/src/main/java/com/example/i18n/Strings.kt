package com.example.i18n

import com.example.model.AppLanguage

object Str {
    fun pick(lang: AppLanguage, zh: String, en: String): String =
        if (lang == AppLanguage.ZH) zh else en
}

fun com.example.model.DigSite.name(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) nameZh else nameEn

fun com.example.model.DigSite.formation(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) formationZh else formationEn

fun com.example.model.DigSite.era(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) eraZh else eraEn

fun com.example.model.DigSite.location(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) locationZh else locationEn

fun com.example.model.DigSite.description(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) descriptionZh else descriptionEn

fun com.example.model.FossilSpecies.name(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) nameZh else nameEn

fun com.example.model.FossilSpecies.era(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) eraZh else eraEn

fun com.example.model.FossilSpecies.notes(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) notesZh else notesEn

fun com.example.model.GearItem.name(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) nameZh else nameEn

fun com.example.model.GearItem.desc(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) descZh else descEn

fun com.example.model.Rarity.label(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) zh else en

fun com.example.model.TaxonClade.label(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) zh else en

fun com.example.model.MusicTheme.label(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) zh else en

fun com.example.model.SfxStyle.label(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) zh else en

fun com.example.model.MissionDef.title(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) titleZh else titleEn

fun com.example.model.MissionDef.desc(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) descZh else descEn

fun com.example.model.RechargePack.title(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) titleZh else titleEn

fun com.example.model.RechargePack.subtitle(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) subtitleZh else subtitleEn

fun com.example.model.RechargePack.tag(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) tagZh else tagEn

fun com.example.model.StratumLayer.name(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) nameZh else nameEn

fun com.example.model.StratumLayer.rockType(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) rockTypeZh else rockTypeEn

fun com.example.model.StratumSpot.label(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) labelZh else labelEn

fun com.example.model.StratumHardness.label(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) zh else en

fun com.example.model.StaminaPack.title(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) titleZh else titleEn

fun com.example.model.StaminaPack.desc(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) descZh else descEn

