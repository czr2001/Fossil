package com.example.model

import kotlin.math.roundToInt
import kotlin.random.Random

object FossilCatalog {

    val sites: List<DigSite> = listOf(
        DigSite(
            id = "backyard_quarry",
            nameZh = "自家后山矿坑",
            nameEn = "Backyard Quarry",
            formationZh = "二叠纪 栖霞组—孤峰组并层",
            formationEn = "Permian Chihsia–Kuhfeng Formation",
            eraZh = "早—中二叠世 (约2.8–2.6亿年前)",
            eraEn = "Early–Middle Permian (~280–260 Ma)",
            locationZh = "中国安徽—南京扬子台地",
            locationEn = "Anhui–Nanjing, South China",
            latitude = 31.1,
            longitude = 118.4,
            ageMa = 270,
            requiredLevel = 1,
            accentColorHex = 0xFFE0A43E,
            descriptionZh = "深灰含硅质页岩与浅灰灰岩互层，富含海相腕足类、苔藓虫、海百合及早期菊石，底部磷质结核层偶见罕见古鲨齿。",
            descriptionEn = "Alternating siliceous shale and limestone rich in marine brachiopods, bryozoans, crinoids, ammonoids, and rare shark teeth."
        ),
        DigSite(
            id = "ediacara_hills",
            nameZh = "埃迪卡拉遗迹",
            nameEn = "Ediacara Hills",
            formationZh = "埃迪卡拉纪 庞德石英岩",
            formationEn = "Ediacaran Rawnsley Quartzite",
            eraZh = "埃迪卡拉纪 (约5.6–5.4亿年前)",
            eraEn = "Ediacaran (~560–541 Ma)",
            locationZh = "南澳大利亚弗林德斯山脉",
            locationEn = "Flinders Ranges, South Australia",
            latitude = -31.3,
            longitude = 138.6,
            ageMa = 555,
            requiredLevel = 2,
            accentColorHex = 0xFFC96A42,
            descriptionZh = "前寒武纪浅海砂岩铸模保存着地球最早的多细胞软躯体宏体生物群落。",
            descriptionEn = "Precambrian sandstone casts preserving Earth's earliest macroscopic multicellular soft-bodied organisms."
        ),
        DigSite(
            id = "chengjiang_biota",
            nameZh = "澄江生物群",
            nameEn = "Chengjiang Biota",
            formationZh = "早寒武世 帽天山页岩",
            formationEn = "Early Cambrian Maotianshan Shales",
            eraZh = "寒武纪第三期 (约5.18亿年前)",
            eraEn = "Cambrian Stage 3 (~518 Ma)",
            locationZh = "中国云南澄江帽天山",
            locationEn = "Maotianshan, Yunnan, China",
            latitude = 24.67,
            longitude = 102.92,
            ageMa = 518,
            requiredLevel = 4,
            accentColorHex = 0xFF4AA87B,
            descriptionZh = "世界罕见的早寒武世特异埋藏宝库，完整保留奇虾、怪诞虫及已知最古老脊椎动物海口鱼。",
            descriptionEn = "World-renowned Konservat-Lagerstätte preserving soft tissues of Anomalocaris, Hallucigenia, and early chordate Haikouichthys."
        ),
        DigSite(
            id = "burgess_shale",
            nameZh = "布尔吉斯页岩",
            nameEn = "Burgess Shale",
            formationZh = "中寒武世 斯蒂芬组泥页岩",
            formationEn = "Middle Cambrian Stephen Formation",
            eraZh = "寒武纪苗岭世 (约5.08亿年前)",
            eraEn = "Cambrian Miaolingian (~508 Ma)",
            locationZh = "加拿大落基山幽鹤国家公园",
            locationEn = "Yoho National Park, Canada",
            latitude = 51.44,
            longitude = -116.47,
            ageMa = 508,
            requiredLevel = 6,
            accentColorHex = 0xFF56B0AC,
            descriptionZh = "寒武纪生命大爆发的巅峰见证，保存了五眼欧巴宾海蝎与脊索动物皮卡虫等奇异门类。",
            descriptionEn = "Iconic Cambrian explosion deposit preserving bizarre body plans like five-eyed Opabinia and early chordate Pikaia."
        ),
        DigSite(
            id = "solnhofen",
            nameZh = "德国索伦霍芬",
            nameEn = "Solnhofen Limestone",
            formationZh = "晚侏罗世 石印石灰岩",
            formationEn = "Late Jurassic Plattenkalk",
            eraZh = "晚侏罗世提通期 (约1.5亿年前)",
            eraEn = "Late Jurassic Tithonian (~150 Ma)",
            locationZh = "德国巴伐利亚阿尔特米尔山谷",
            locationEn = "Bavaria, Germany",
            latitude = 48.89,
            longitude = 11.00,
            ageMa = 150,
            requiredLevel = 8,
            accentColorHex = 0xFF8C7AE6,
            descriptionZh = "高盐泻湖超细微晶石灰岩，连羽毛印痕与蜻蜓翅脉都纤毫毕现，是始祖鸟的故乡。",
            descriptionEn = "Lithographic lagoonal limestone capturing delicate dragonfly wings, pterosaur membranes, and Archaeopteryx feathers."
        ),
        DigSite(
            id = "jehol_biota",
            nameZh = "辽西热河生物群",
            nameEn = "Jehol Biota",
            formationZh = "早白垩世 义县组湖相页岩",
            formationEn = "Early Cretaceous Yixian Formation",
            eraZh = "早白垩世 (约1.25亿年前)",
            eraEn = "Early Cretaceous (~125 Ma)",
            locationZh = "中国辽宁北票—凌源盆地",
            locationEn = "Liaoning, Northeast China",
            latitude = 41.6,
            longitude = 120.8,
            ageMa = 125,
            requiredLevel = 10,
            accentColorHex = 0xFFE66767,
            descriptionZh = "火山灰与湖相沉积封存了带羽毛恐龙、孔子鸟与早期被子植物的中生代庞贝。",
            descriptionEn = "Volcanic lake sediments preserving feathered dinosaurs, Confuciusornis, and early angiosperms in exquisite detail."
        )
    )

    val strataBySite: Map<String, List<StratumLayer>> = mapOf(
        "backyard_quarry" to listOf(
            StratumLayer(
                id = "bq_kuhfeng_shale",
                siteId = "backyard_quarry",
                nameZh = "上层 · 孤峰组硅质页岩",
                nameEn = "Upper · Kuhfeng Siliceous Shale",
                rockTypeZh = "薄层黑灰硅质页岩，节理清晰易劈开",
                rockTypeEn = "Fissile dark siliceous shale, splits cleanly",
                hardness = StratumHardness.SOFT,
                colorTopHex = 0xFF47544D,
                colorBottomHex = 0xFF36403B,
                featuredSpeciesIds = listOf("fenestella", "crinoid_stem", "altudoceras", "kuhfengoceras"),
                rareBoost = 1.1,
                spots = listOf(
                    StratumSpot("bq_s1", "页岩风化坡", "Shale Scree", 0.22f, 0.48f, 0.80, 0),
                    StratumSpot("bq_s2", "菊石层理面", "Ammonoid Bedding", 0.52f, 0.56f, 0.92, 6),
                    StratumSpot("bq_s3", "裂隙露头", "Fissure Outcrop", 0.80f, 0.44f, 0.85, 3)
                )
            ),
            StratumLayer(
                id = "bq_chihsia_limestone",
                siteId = "backyard_quarry",
                nameZh = "中层 · 栖霞组瘤状灰岩",
                nameEn = "Middle · Chihsia Nodular Limestone",
                rockTypeZh = "深灰致密生物碎屑灰岩，富含蜓与珊瑚",
                rockTypeEn = "Dense bioclastic limestone rich in fusulinids & corals",
                hardness = StratumHardness.MEDIUM,
                colorTopHex = 0xFF5D5748,
                colorBottomHex = 0xFF4A4438,
                featuredSpeciesIds = listOf("dictyoclostus", "fusulinid", "waagenophyllum", "pseudotirolites"),
                rareBoost = 1.45,
                spots = listOf(
                    StratumSpot("bq_m1", "灰岩结核体", "Carbonate Nodule", 0.26f, 0.52f, 0.88, 8),
                    StratumSpot("bq_m2", "腕足密集带", "Brachiopod Bed", 0.56f, 0.45f, 0.94, 5),
                    StratumSpot("bq_m3", "燧石夹层", "Chert Interbed", 0.82f, 0.58f, 0.84, 10)
                )
            ),
            StratumLayer(
                id = "bq_basal_phosphatic",
                siteId = "backyard_quarry",
                nameZh = "底层 · 含磷黑色泥岩结核",
                nameEn = "Basal · Phosphatic Black Mudstone",
                rockTypeZh = "极坚硬含磷硅质岩心，极小概率埋藏古鲨齿",
                rockTypeEn = "Ultra-hard phosphatic concretions; hosts rare shark teeth",
                hardness = StratumHardness.VERY_HARD,
                colorTopHex = 0xFF2B2D33,
                colorBottomHex = 0xFF1A1B20,
                featuredSpeciesIds = listOf("altudoceras", "kuhfengoceras", "pseudotirolites", "petalodus", "helicoprion"),
                rareBoost = 2.4,
                spots = listOf(
                    StratumSpot("bq_b1", "磷质硬核", "Phosphatic Core", 0.24f, 0.50f, 0.78, 12),
                    StratumSpot("bq_b2", "深层海沟相", "Deep Basinal Lens", 0.55f, 0.54f, 0.86, 16),
                    StratumSpot("bq_b3", "古鲨齿富集带", "Chondrichthyan Seam", 0.81f, 0.48f, 0.82, 18)
                )
            )
        ),
        "ediacara_hills" to listOf(
            StratumLayer(
                id = "ed_sandstone_top",
                siteId = "ediacara_hills",
                nameZh = "上层 · 波痕浅海砂岩",
                nameEn = "Upper · Wave-Rippled Sandstone",
                rockTypeZh = "红褐色浅海细砂岩，常见水母铸模",
                rockTypeEn = "Red-ochre shallow sandstone with quilted casts",
                hardness = StratumHardness.SOFT,
                colorTopHex = 0xFF7D5038,
                colorBottomHex = 0xFF633E2B,
                featuredSpeciesIds = listOf("dickinsonia", "spriggina"),
                rareBoost = 1.0,
                spots = listOf(
                    StratumSpot("ed_s1", "波痕砂面", "Ripple Surface", 0.25f, 0.5f, 0.86, 2),
                    StratumSpot("ed_s2", "菌席层面", "Microbial Mat", 0.54f, 0.48f, 0.92, 6),
                    StratumSpot("ed_s3", "风化砂岩块", "Sandstone Slab", 0.80f, 0.54f, 0.80, 4)
                )
            ),
            StratumLayer(
                id = "ed_quartzite_mid",
                siteId = "ediacara_hills",
                nameZh = "中层 · 庞德正石英岩层",
                nameEn = "Middle · Rawnsley Orthoquartzite",
                rockTypeZh = "胶结紧密的硅质砂岩，保存精致分形叶状体",
                rockTypeEn = "Silica-cemented quartzite preserving fractal fronds",
                hardness = StratumHardness.HARD,
                colorTopHex = 0xFF6B483A,
                colorBottomHex = 0xFF4F342A,
                featuredSpeciesIds = listOf("charnia", "tribrachidium", "dickinsonia"),
                rareBoost = 1.6,
                spots = listOf(
                    StratumSpot("ed_m1", "石英岩断崖", "Quartzite Ledge", 0.24f, 0.52f, 0.88, 9),
                    StratumSpot("ed_m2", "深海扇叶层", "Frond Horizon", 0.55f, 0.46f, 0.92, 12),
                    StratumSpot("ed_m3", "三辐射模层", "Triradial Lens", 0.81f, 0.53f, 0.84, 14)
                )
            ),
            StratumLayer(
                id = "ed_basal_silt",
                siteId = "ediacara_hills",
                nameZh = "底层 · 冰碛上覆硬粉砂岩",
                nameEn = "Basal · Sub-Tidal Hard Siltstone",
                rockTypeZh = "极硬前寒武粉砂岩，保留金伯拉虫刮食迹",
                rockTypeEn = "Dense siltstone bearing Kimberella radula traces",
                hardness = StratumHardness.VERY_HARD,
                colorTopHex = 0xFF463532,
                colorBottomHex = 0xFF2D2220,
                featuredSpeciesIds = listOf("tribrachidium", "kimberella", "charnia"),
                rareBoost = 2.3,
                spots = listOf(
                    StratumSpot("ed_b1", "刮痕化石带", "Grazing Trace Bed", 0.26f, 0.50f, 0.84, 14),
                    StratumSpot("ed_b2", "底部结核层", "Basal Horizon", 0.55f, 0.52f, 0.88, 16),
                    StratumSpot("ed_b3", "深部硬岩缝", "Deep Seam", 0.80f, 0.48f, 0.80, 18)
                )
            )
        ),
        "chengjiang_biota" to listOf(
            StratumLayer(
                id = "cj_yellow_mud",
                siteId = "chengjiang_biota",
                nameZh = "上层 · 浅黄风化泥页岩",
                nameEn = "Upper · Buff Weathered Mudstone",
                rockTypeZh = "质地细腻的帽天山风化泥岩，易劈出高肌虫",
                rockTypeEn = "Fine buff mudstone rich in bradoriids",
                hardness = StratumHardness.SOFT,
                colorTopHex = 0xFF8C7A4D,
                colorBottomHex = 0xFF70613C,
                featuredSpeciesIds = listOf("kunmingella", "naraoia"),
                rareBoost = 1.1,
                spots = listOf(
                    StratumSpot("cj_s1", "虫群层片", "Bradoriid Lamina", 0.24f, 0.48f, 0.90, 4),
                    StratumSpot("cj_s2", "黄泥剥离面", "Weathered Plane", 0.54f, 0.54f, 0.88, 6),
                    StratumSpot("cj_s3", "浅层探坑", "Shallow Pit", 0.80f, 0.46f, 0.84, 3)
                )
            ),
            StratumLayer(
                id = "cj_event_shale",
                siteId = "chengjiang_biota",
                nameZh = "中层 · 灰绿灾变埋藏层",
                nameEn = "Middle · Event-Bed Grey Shale",
                rockTypeZh = "快速泥流掩埋的灰绿页岩，软躯体附肢清晰",
                rockTypeEn = "Rapid-burial grey-green shale preserving soft limbs",
                hardness = StratumHardness.MEDIUM,
                colorTopHex = 0xFF4F6658,
                colorBottomHex = 0xFF3B4D42,
                featuredSpeciesIds = listOf("naraoia", "hallucigenia", "anomalocaris"),
                rareBoost = 1.65,
                spots = listOf(
                    StratumSpot("cj_m1", "泥流事件面", "Tempestite Bed", 0.25f, 0.50f, 0.90, 8),
                    StratumSpot("cj_m2", "奇虾掠肢层", "Anomalocaris Zone", 0.54f, 0.48f, 0.92, 12),
                    StratumSpot("cj_m3", "叶足动物窝", "Lobopodian Pocket", 0.80f, 0.55f, 0.86, 10)
                )
            ),
            StratumLayer(
                id = "cj_basal_black",
                siteId = "chengjiang_biota",
                nameZh = "底层 · 深部富铁钙质泥岩",
                nameEn = "Basal · Ferruginous Deep Mudstone",
                rockTypeZh = "高密度含铁泥岩，极少数层面保留原始脊椎动物海口鱼",
                rockTypeEn = "Iron-rich mudstone preserving early vertebrate Haikouichthys",
                hardness = StratumHardness.VERY_HARD,
                colorTopHex = 0xFF33403A,
                colorBottomHex = 0xFF202925,
                featuredSpeciesIds = listOf("anomalocaris", "haikouichthys", "hallucigenia"),
                rareBoost = 2.4,
                spots = listOf(
                    StratumSpot("cj_b1", "脊索化石带", "Chordate Seam", 0.26f, 0.50f, 0.84, 15),
                    StratumSpot("cj_b2", "深海盆地相", "Basinal Core", 0.56f, 0.52f, 0.88, 18),
                    StratumSpot("cj_b3", "黄铁矿化层", "Pyritized Band", 0.81f, 0.48f, 0.82, 16)
                )
            )
        ),
        "burgess_shale" to listOf(
            StratumLayer(
                id = "bs_walcott_upper",
                siteId = "burgess_shale",
                nameZh = "上层 · 沃尔科特采坑浅板岩",
                nameEn = "Upper · Walcott Quarry Slate",
                rockTypeZh = "经典硅质板岩，马尔虫成片分布",
                rockTypeEn = "Classic fissile phyllite teeming with Marrella",
                hardness = StratumHardness.MEDIUM,
                colorTopHex = 0xFF4B5C63,
                colorBottomHex = 0xFF37454A,
                featuredSpeciesIds = listOf("marella", "wiwaxia"),
                rareBoost = 1.15,
                spots = listOf(
                    StratumSpot("bs_s1", "马尔虫层", "Marrella Bed", 0.24f, 0.50f, 0.90, 4),
                    StratumSpot("bs_s2", "虹彩鳞片带", "Iridescent Slate", 0.54f, 0.52f, 0.88, 7),
                    StratumSpot("bs_s3", "冰川边缘岩", "Glacial Ledge", 0.80f, 0.46f, 0.84, 5)
                )
            ),
            StratumLayer(
                id = "bs_greater_phyllopod",
                siteId = "burgess_shale",
                nameZh = "中层 · 大叶足动物碳膜层",
                nameEn = "Middle · Greater Phyllopod Bed",
                rockTypeZh = "高硬度黑色泥质板岩，保存五眼欧巴宾海蝎碳膜",
                rockTypeEn = "Hard black mudstone preserving carbonized Opabinia films",
                hardness = StratumHardness.HARD,
                colorTopHex = 0xFF333F45,
                colorBottomHex = 0xFF232C30,
                featuredSpeciesIds = listOf("sidneyia", "opabinia", "wiwaxia"),
                rareBoost = 1.75,
                spots = listOf(
                    StratumSpot("bs_m1", "碳质薄膜层", "Carbon Film Bed", 0.24f, 0.52f, 0.88, 10),
                    StratumSpot("bs_m2", "海蝎埋藏面", "Opabinia Horizon", 0.55f, 0.46f, 0.91, 14),
                    StratumSpot("bs_m3", "海底滑坡带", "Slump Deposit", 0.81f, 0.54f, 0.84, 11)
                )
            ),
            StratumLayer(
                id = "bs_cathedral_reef",
                siteId = "burgess_shale",
                nameZh = "底层 · 圣殿礁陡崖硬泥岩",
                nameEn = "Basal · Cathedral Escarpment Shale",
                rockTypeZh = "极坚硬变质钙质页岩，蕴藏原始脊索动物皮卡虫",
                rockTypeEn = "Metamorphosed hard calcareous shale yielding Pikaia",
                hardness = StratumHardness.VERY_HARD,
                colorTopHex = 0xFF242D33,
                colorBottomHex = 0xFF151B1F,
                featuredSpeciesIds = listOf("opabinia", "pikaia", "sidneyia"),
                rareBoost = 2.5,
                spots = listOf(
                    StratumSpot("bs_b1", "陡崖基脚", "Escarpment Toe", 0.25f, 0.50f, 0.84, 15),
                    StratumSpot("bs_b2", "脊索肌节带", "Pikaia Seam", 0.55f, 0.52f, 0.88, 18),
                    StratumSpot("bs_b3", "深部硅质核", "Siliceous Core", 0.80f, 0.48f, 0.82, 16)
                )
            )
        ),
        "solnhofen" to listOf(
            StratumLayer(
                id = "sn_flein_upper",
                siteId = "solnhofen",
                nameZh = "上层 · 菲林薄层石印灰岩",
                nameEn = "Upper · Flinz Thin Lithographic Beds",
                rockTypeZh = "奶油色微晶灰岩薄板，常现中鲎与古蜻蜓",
                rockTypeEn = "Creamy micritic slabs preserving horseshoe crabs & dragonflies",
                hardness = StratumHardness.MEDIUM,
                colorTopHex = 0xFF9C9178,
                colorBottomHex = 0xFF7D745F,
                featuredSpeciesIds = listOf("mesolimulus", "libellulium"),
                rareBoost = 1.2,
                spots = listOf(
                    StratumSpot("sn_s1", "行迹石板", "Trackway Slab", 0.24f, 0.50f, 0.90, 5),
                    StratumSpot("sn_s2", "翅脉印痕层", "Wing-Impression Bed", 0.54f, 0.52f, 0.92, 8),
                    StratumSpot("sn_s3", "泻湖浅滩岩", "Lagoonal Bench", 0.80f, 0.46f, 0.85, 6)
                )
            ),
            StratumLayer(
                id = "sn_plattenkalk_mid",
                siteId = "solnhofen",
                nameZh = "中层 · 致密石版灰岩层",
                nameEn = "Middle · Dense Plattenkalk Quarry",
                rockTypeZh = "结构致密的高纯灰岩，翼龙翼膜与硬鳞鱼共存",
                rockTypeEn = "Dense lithographic limestone yielding pterosaurs & fishes",
                hardness = StratumHardness.HARD,
                colorTopHex = 0xFF756D5C,
                colorBottomHex = 0xFF5A5447,
                featuredSpeciesIds = listOf("aspidorhynchus", "rhamphorhynchus", "libellulium"),
                rareBoost = 1.8,
                spots = listOf(
                    StratumSpot("sn_m1", "鱼骨富集层", "Fish Mortality Bed", 0.25f, 0.50f, 0.90, 10),
                    StratumSpot("sn_m2", "翼龙翼膜带", "Pterosaur Seam", 0.55f, 0.48f, 0.92, 14),
                    StratumSpot("sn_m3", "缺氧底层石", "Anoxic Limestone", 0.81f, 0.55f, 0.86, 12)
                )
            ),
            StratumLayer(
                id = "sn_eichstatt_basal",
                siteId = "solnhofen",
                nameZh = "底层 · 艾希施泰特始祖鸟层",
                nameEn = "Basal · Eichstätt Archaeopteryx Bed",
                rockTypeZh = "极硬含硅石版灰岩，传世始祖鸟羽毛印痕唯一产层",
                rockTypeEn = "Ultra-dense siliceous Plattenkalk famous for Archaeopteryx",
                hardness = StratumHardness.VERY_HARD,
                colorTopHex = 0xFF4F4A3E,
                colorBottomHex = 0xFF343129,
                featuredSpeciesIds = listOf("rhamphorhynchus", "archaeopteryx", "aspidorhynchus"),
                rareBoost = 2.6,
                spots = listOf(
                    StratumSpot("sn_b1", "羽痕石版", "Feather Lithograph", 0.25f, 0.52f, 0.85, 16),
                    StratumSpot("sn_b2", "泻湖深坑", "Deep Lagoon Pit", 0.56f, 0.50f, 0.90, 20),
                    StratumSpot("sn_b3", "主采石底层", "Master Quarry Floor", 0.80f, 0.48f, 0.84, 18)
                )
            )
        ),
        "jehol_biota" to listOf(
            StratumLayer(
                id = "jh_lake_shale_top",
                siteId = "jehol_biota",
                nameZh = "上层 · 尖山沟纸状湖相页岩",
                nameEn = "Upper · Jianshangou Paper Shale",
                rockTypeZh = "薄如书页的灰白页岩，狼鳍鱼与蜉蝣极易劈出",
                rockTypeEn = "Paper-thin lacustrine shale rich in Lycoptera & mayflies",
                hardness = StratumHardness.SOFT,
                colorTopHex = 0xFF7C7970,
                colorBottomHex = 0xFF615E57,
                featuredSpeciesIds = listOf("lycoptera", "ephemeropsis"),
                rareBoost = 1.15,
                spots = listOf(
                    StratumSpot("jh_s1", "鱼群灾变层", "Mass-Fish Lamina", 0.24f, 0.50f, 0.92, 5),
                    StratumSpot("jh_s2", "水生昆虫带", "Mayfly Horizon", 0.54f, 0.52f, 0.90, 7),
                    StratumSpot("jh_s3", "湖滨凝灰层", "Lakeshore Tuff", 0.80f, 0.46f, 0.85, 4)
                )
            ),
            StratumLayer(
                id = "jh_tuff_mid",
                siteId = "jehol_biota",
                nameZh = "中层 · 火山凝灰质粉砂岩",
                nameEn = "Middle · Volcanic Tuffaceous Siltstone",
                rockTypeZh = "硬质火山灰沉积岩，孔子鸟与中华龙鸟主要产区",
                rockTypeEn = "Hard volcanic ash-siltstone preserving Confuciusornis & Sinosauropteryx",
                hardness = StratumHardness.HARD,
                colorTopHex = 0xFF5D534D,
                colorBottomHex = 0xFF423B37,
                featuredSpeciesIds = listOf("confuciusornis", "sinosauropteryx", "lycoptera"),
                rareBoost = 1.85,
                spots = listOf(
                    StratumSpot("jh_m1", "古鸟群落面", "Avian Cluster Bed", 0.25f, 0.50f, 0.90, 12),
                    StratumSpot("jh_m2", "绒羽恐龙带", "Protofeather Seam", 0.55f, 0.48f, 0.92, 15),
                    StratumSpot("jh_m3", "玄武凝灰核", "Basaltic Tuff Core", 0.81f, 0.54f, 0.86, 12)
                )
            ),
            StratumLayer(
                id = "jh_basal_basalt",
                siteId = "jehol_biota",
                nameZh = "底层 · 义县组深层硅化灰页岩",
                nameEn = "Basal · Deep Silicified Yixian Shale",
                rockTypeZh = "硅化极硬岩层，蕴藏四翼彩虹羽毛小盗龙",
                rockTypeEn = "Ultra-hard silicified ash bed hiding iridescent Microraptor",
                hardness = StratumHardness.VERY_HARD,
                colorTopHex = 0xFF3A3432,
                colorBottomHex = 0xFF211E1D,
                featuredSpeciesIds = listOf("sinosauropteryx", "microraptor", "confuciusornis"),
                rareBoost = 2.7,
                spots = listOf(
                    StratumSpot("jh_b1", "四翼恐龙层", "Dromaeosaur Seam", 0.25f, 0.50f, 0.86, 16),
                    StratumSpot("jh_b2", "硅化火山灰核", "Silicified Ash Lens", 0.56f, 0.52f, 0.90, 20),
                    StratumSpot("jh_b3", "深湖缺氧底", "Deep Anoxic Floor", 0.80f, 0.48f, 0.84, 18)
                )
            )
        )
    )

    val speciesList: List<FossilSpecies> = listOf(
        // 1. Backyard Quarry (Permian Chihsia-Kuhfeng)
        FossilSpecies(
            id = "dictyoclostus",
            nameZh = "南京长身贝",
            nameEn = "Nanjing Productid Brachiopod",
            latinName = "Dictyoclostus nankingensis",
            siteId = "backyard_quarry",
            clade = TaxonClade.PALEOZOIC_BENTHOS,
            eraZh = "早二叠世栖霞期",
            eraEn = "Early Permian Chihsian",
            rarity = Rarity.COMMON,
            weight = 32.0,
            minSizeCm = 3.0,
            maxSizeCm = 7.8,
            baseValue = 32,
            baseXp = 24,
            artType = FossilArtType.BRACHIOPOD,
            notesZh = "栖霞组灰岩中最具代表性的腕足动物，壳面具网格状放射纹与长刺基。",
            notesEn = "Signature Chihsia Limestone brachiopod bearing reticulate ribs and spine bases."
        ),
        FossilSpecies(
            id = "crinoid_stem",
            nameZh = "二叠海百合茎",
            nameEn = "Permian Crinoid Columnals",
            latinName = "Permocrinus columnalis",
            siteId = "backyard_quarry",
            clade = TaxonClade.PALEOZOIC_BENTHOS,
            eraZh = "早—中二叠世",
            eraEn = "Early–Middle Permian",
            rarity = Rarity.COMMON,
            weight = 28.0,
            minSizeCm = 2.5,
            maxSizeCm = 14.5,
            baseValue = 35,
            baseXp = 26,
            artType = FossilArtType.CRINOID,
            notesZh = "棘皮动物海百合的钙质茎骨板节，横截面呈五角星或圆盘状。",
            notesEn = "Articulated ossicle rings from filter-feeding crinoids with pentagonal lumen canals."
        ),
        FossilSpecies(
            id = "fenestella",
            nameZh = "窗格苔藓虫",
            nameEn = "Lace Fenestellid Bryozoan",
            latinName = "Fenestella retiformis",
            siteId = "backyard_quarry",
            clade = TaxonClade.PALEOZOIC_BENTHOS,
            eraZh = "二叠纪",
            eraEn = "Permian",
            rarity = Rarity.COMMON,
            weight = 22.0,
            minSizeCm = 2.8,
            maxSizeCm = 9.5,
            baseValue = 38,
            baseXp = 28,
            artType = FossilArtType.BRYOZOAN,
            notesZh = "呈精巧渔网状扇形展开的群体苔藓虫化石，常见于硅质页岩层面。",
            notesEn = "Delicate fan-like colonial bryozoan mesh frequently preserved on siliceous shale bedding planes."
        ),
        FossilSpecies(
            id = "fusulinid",
            nameZh = "栖霞纺锤虫 (䗴)",
            nameEn = "Chihsia Fusulinid",
            latinName = "Schwagerina chihsiaensis",
            siteId = "backyard_quarry",
            clade = TaxonClade.PALEOZOIC_BENTHOS,
            eraZh = "早二叠世栖霞期",
            eraEn = "Early Permian Chihsian",
            rarity = Rarity.UNCOMMON,
            weight = 15.0,
            minSizeCm = 0.8,
            maxSizeCm = 2.4,
            baseValue = 54,
            baseXp = 40,
            artType = FossilArtType.FUSULINID,
            notesZh = "形如麦粒的古生代大型有孔虫，是划分二叠纪地层的重要标准化石。",
            notesEn = "Grain-shaped giant foraminiferan used as an index fossil for Permian carbonate biostratigraphy."
        ),
        FossilSpecies(
            id = "waagenophyllum",
            nameZh = "梁山丛状珊瑚",
            nameEn = "Waagenophyllum Colonial Coral",
            latinName = "Waagenophyllum indicum",
            siteId = "backyard_quarry",
            clade = TaxonClade.PALEOZOIC_BENTHOS,
            eraZh = "中—晚二叠世",
            eraEn = "Middle–Late Permian",
            rarity = Rarity.UNCOMMON,
            weight = 12.0,
            minSizeCm = 4.5,
            maxSizeCm = 16.0,
            baseValue = 62,
            baseXp = 46,
            artType = FossilArtType.CORAL,
            notesZh = "四射珊瑚目繁盛期的丛状造礁珊瑚，横切面可见放射状精细隔壁。",
            notesEn = "Fasciculate rugose coral displaying intricate radiating septa in transverse limestone polish."
        ),
        FossilSpecies(
            id = "altudoceras",
            nameZh = "阿尔图菊石",
            nameEn = "Altudoceras Ammonoid",
            latinName = "Altudoceras altudense",
            siteId = "backyard_quarry",
            clade = TaxonClade.CEPHALOPODA,
            eraZh = "中二叠世孤峰期",
            eraEn = "Middle Permian Kuhfengian",
            rarity = Rarity.RARE,
            weight = 7.0,
            minSizeCm = 4.0,
            maxSizeCm = 18.5,
            baseValue = 115,
            baseXp = 75,
            artType = FossilArtType.AMMONITE_RIBBED,
            notesZh = "孤峰组标志性齿菊石目化石，壳体呈紧卷饼状，肋纹清晰优美。",
            notesEn = "Diagnostic Kuhfeng Formation ceratitid ammonoid with tightly involute whorls and crisp ribbing.",
            ammonite = true
        ),
        FossilSpecies(
            id = "kuhfengoceras",
            nameZh = "孤峰菊石",
            nameEn = "Kuhfengoceras Ammonoid",
            latinName = "Kuhfengoceras gufengense",
            siteId = "backyard_quarry",
            clade = TaxonClade.CEPHALOPODA,
            eraZh = "中二叠世孤峰期",
            eraEn = "Middle Permian Kuhfengian",
            rarity = Rarity.RARE,
            weight = 5.5,
            minSizeCm = 3.5,
            maxSizeCm = 15.0,
            baseValue = 130,
            baseXp = 85,
            artType = FossilArtType.AMMONITE_ORNATE,
            notesZh = "以安徽泾县孤峰组命名的珍稀菊石，缝合线具复杂齿状褶曲。",
            notesEn = "Named after the Kuhfeng Formation; prized for complex serrated suture patterns.",
            ammonite = true
        ),
        FossilSpecies(
            id = "pseudotirolites",
            nameZh = "假提罗菊石",
            nameEn = "Pseudotirolites Ammonoid",
            latinName = "Pseudotirolites asiaticus",
            siteId = "backyard_quarry",
            clade = TaxonClade.CEPHALOPODA,
            eraZh = "晚二叠世",
            eraEn = "Late Permian",
            rarity = Rarity.EPIC,
            weight = 2.2,
            minSizeCm = 5.5,
            maxSizeCm = 22.0,
            baseValue = 220,
            baseXp = 148,
            artType = FossilArtType.AMMONITE_SPINY,
            notesZh = "腹缘发育显著瘤突与粗壮肋脊的稀有菊石，是二叠纪末大海退前的瑰宝。",
            notesEn = "Ornate Permian ammonoid bearing bold ventrolateral tubercles along its outer whorl.",
            ammonite = true
        ),
        FossilSpecies(
            id = "petalodus",
            nameZh = "瓣齿鲨牙",
            nameEn = "Petalodus Shark Tooth",
            latinName = "Petalodus ohioensis",
            siteId = "backyard_quarry",
            clade = TaxonClade.CHONDRICHTHYES,
            eraZh = "早—中二叠世",
            eraEn = "Early–Middle Permian",
            rarity = Rarity.MYTHIC,
            weight = 0.65,
            minSizeCm = 2.2,
            maxSizeCm = 5.8,
            baseValue = 480,
            baseXp = 320,
            artType = FossilArtType.PETALODUS_TOOTH,
            notesZh = "瓣齿鲨目压碎型宽瓣状牙齿，釉质光泽如玉，华南二叠系中极为罕见。",
            notesEn = "Broad, enamel-glazed crushing tooth of a petalodont cartilaginous fish—exceedingly rare in South China."
        ),
        FossilSpecies(
            id = "helicoprion",
            nameZh = "旋齿鲨齿环",
            nameEn = "Helicoprion Tooth Whorl",
            latinName = "Helicoprion bessonowi",
            siteId = "backyard_quarry",
            clade = TaxonClade.CHONDRICHTHYES,
            eraZh = "早—中二叠世",
            eraEn = "Early–Middle Permian",
            rarity = Rarity.MYTHIC,
            weight = 0.35,
            minSizeCm = 12.0,
            maxSizeCm = 42.0,
            baseValue = 650,
            baseXp = 440,
            artType = FossilArtType.HELICOPRION_WHORL,
            notesZh = "极具传奇色彩的二叠纪巨型软骨鱼下颌螺旋齿环，如圆锯般逐代向内盘卷。",
            notesEn = "Legendary buzzsaw-like mandibular tooth whorl of a Permian eugeneodont holocephalan."
        ),

        // 2. Ediacara Hills
        FossilSpecies(
            id = "dickinsonia",
            nameZh = "狄更逊水母",
            nameEn = "Dickinsonia",
            latinName = "Dickinsonia costata",
            siteId = "ediacara_hills",
            clade = TaxonClade.EDIACARAN,
            eraZh = "埃迪卡拉纪",
            eraEn = "Ediacaran",
            rarity = Rarity.UNCOMMON,
            weight = 28.0,
            minSizeCm = 4.0,
            maxSizeCm = 35.0,
            baseValue = 75,
            baseXp = 58,
            artType = FossilArtType.DICKINSONIA,
            notesZh = "呈错位对称肋片状的埃迪卡拉标志生物，脂质分子印证其属于最早的动物界成员。",
            notesEn = "Quilted glide-symmetric mat-grazer confirmed via cholesterol biomarkers as an early animal."
        ),
        FossilSpecies(
            id = "charnia",
            nameZh = "查尼亚虫",
            nameEn = "Charnia",
            latinName = "Charnia masoni",
            siteId = "ediacara_hills",
            clade = TaxonClade.EDIACARAN,
            eraZh = "埃迪卡拉纪",
            eraEn = "Ediacaran",
            rarity = Rarity.RARE,
            weight = 18.0,
            minSizeCm = 8.0,
            maxSizeCm = 48.0,
            baseValue = 135,
            baseXp = 102,
            artType = FossilArtType.CHARNIA,
            notesZh = "如羽毛叶状的分形固着生物，代表人类最早确认的前寒武纪大型生物化石。",
            notesEn = "Fractal-branching frondose rangeomorph, historically the first accepted Precambrian macrofossil."
        ),
        FossilSpecies(
            id = "spriggina",
            nameZh = "斯普里格蠕虫",
            nameEn = "Spriggina",
            latinName = "Spriggina floundersi",
            siteId = "ediacara_hills",
            clade = TaxonClade.EDIACARAN,
            eraZh = "埃迪卡拉纪",
            eraEn = "Ediacaran",
            rarity = Rarity.RARE,
            weight = 14.0,
            minSizeCm = 2.0,
            maxSizeCm = 5.5,
            baseValue = 150,
            baseXp = 112,
            artType = FossilArtType.SPRIGGINA,
            notesZh = "具有新月形头部与分节躯干的前寒武纪爬行动物，被视作节肢动物远祖的候选者。",
            notesEn = "Crescent-headed segmented Ediacaran bilaterian long compared with early arthropods."
        ),
        FossilSpecies(
            id = "tribrachidium",
            nameZh = "三腕虫",
            nameEn = "Tribrachidium",
            latinName = "Tribrachidium heraldicum",
            siteId = "ediacara_hills",
            clade = TaxonClade.EDIACARAN,
            eraZh = "埃迪卡拉纪",
            eraEn = "Ediacaran",
            rarity = Rarity.EPIC,
            weight = 5.0,
            minSizeCm = 1.5,
            maxSizeCm = 4.8,
            baseValue = 250,
            baseXp = 185,
            artType = FossilArtType.TRIBRACHIDIUM,
            notesZh = "自然界罕见的三辐射旋转对称生物，三条螺旋臂在寒武纪前夕便已灭绝。",
            notesEn = "Enigmatic triradially symmetric disc exhibiting three spiraled arms extinct before the Cambrian."
        ),
        FossilSpecies(
            id = "kimberella",
            nameZh = "金伯拉虫",
            nameEn = "Kimberella",
            latinName = "Kimberella quadrata",
            siteId = "ediacara_hills",
            clade = TaxonClade.EDIACARAN,
            eraZh = "埃迪卡拉纪",
            eraEn = "Ediacaran",
            rarity = Rarity.MYTHIC,
            weight = 2.0,
            minSizeCm = 3.0,
            maxSizeCm = 15.0,
            baseValue = 500,
            baseXp = 360,
            artType = FossilArtType.KIMBERELLA,
            notesZh = "带有齿舌刮食痕迹的早期两侧对称动物，可能是已知最古老的软体动物近亲。",
            notesEn = "Early bilaterian associated with radula-like grazing trace fossils, possibly a stem mollusk."
        ),

        // 3. Chengjiang Biota
        FossilSpecies(
            id = "kunmingella",
            nameZh = "双瓣昆明虫",
            nameEn = "Kunmingella",
            latinName = "Kunmingella douvillei",
            siteId = "chengjiang_biota",
            clade = TaxonClade.CAMBRIAN_ARTHROPODA,
            eraZh = "早寒武世",
            eraEn = "Early Cambrian",
            rarity = Rarity.COMMON,
            weight = 30.0,
            minSizeCm = 0.6,
            maxSizeCm = 1.8,
            baseValue = 68,
            baseXp = 52,
            artType = FossilArtType.TRILOBITE_SOFT,
            notesZh = "帽天山页岩中最繁盛的高肌虫类节肢动物，常成群出现。",
            notesEn = "Abundant bradoriid arthropod preserving delicate antennae and biramous limbs in Yunnan shales."
        ),
        FossilSpecies(
            id = "naraoia",
            nameZh = "刺尾纳罗虫",
            nameEn = "Naraoia",
            latinName = "Naraoia spinosa",
            siteId = "chengjiang_biota",
            clade = TaxonClade.CAMBRIAN_ARTHROPODA,
            eraZh = "早寒武世",
            eraEn = "Early Cambrian",
            rarity = Rarity.UNCOMMON,
            weight = 22.0,
            minSizeCm = 2.2,
            maxSizeCm = 5.4,
            baseValue = 105,
            baseXp = 78,
            artType = FossilArtType.TRILOBITE_SOFT,
            notesZh = "缺乏钙化背甲的软体三叶虫近亲，消化道腺体与附肢纤毛清晰可见。",
            notesEn = "Unmineralized trilobite relative famous for beautifully preserved digestive diverticula."
        ),
        FossilSpecies(
            id = "hallucigenia",
            nameZh = "强壮怪诞虫",
            nameEn = "Hallucigenia",
            latinName = "Hallucigenia fortis",
            siteId = "chengjiang_biota",
            clade = TaxonClade.CAMBRIAN_ARTHROPODA,
            eraZh = "早寒武世",
            eraEn = "Early Cambrian",
            rarity = Rarity.RARE,
            weight = 12.0,
            minSizeCm = 1.2,
            maxSizeCm = 3.5,
            baseValue = 190,
            baseXp = 138,
            artType = FossilArtType.HALLUCIGENIA,
            notesZh = "背生七对刚性防御棘刺、腹侧长有爪足的叶足动物奇观。",
            notesEn = "Iconic lobopodian armored with paired dorsal spines and clawed walking appendages."
        ),
        FossilSpecies(
            id = "anomalocaris",
            nameZh = "帚状奇虾",
            nameEn = "Anomalocaris",
            latinName = "Anomalocaris saron",
            siteId = "chengjiang_biota",
            clade = TaxonClade.CAMBRIAN_ARTHROPODA,
            eraZh = "早寒武世",
            eraEn = "Early Cambrian",
            rarity = Rarity.EPIC,
            weight = 5.0,
            minSizeCm = 18.0,
            maxSizeCm = 65.0,
            baseValue = 350,
            baseXp = 250,
            artType = FossilArtType.ANOMALOCARIS,
            notesZh = "寒武纪海洋无可争议的顶级掠食者，拥有柄状复眼、放射状口器与分节掠肢。",
            notesEn = "Apex predator of Cambrian seas wielding raptorial frontal appendages and stalked compound eyes."
        ),
        FossilSpecies(
            id = "haikouichthys",
            nameZh = "耳材村海口鱼",
            nameEn = "Haikouichthys",
            latinName = "Haikouichthys ercaicunensis",
            siteId = "chengjiang_biota",
            clade = TaxonClade.CHONDRICHTHYES,
            eraZh = "早寒武世",
            eraEn = "Early Cambrian",
            rarity = Rarity.MYTHIC,
            weight = 1.8,
            minSizeCm = 1.8,
            maxSizeCm = 3.6,
            baseValue = 680,
            baseXp = 470,
            artType = FossilArtType.EARLY_FISH,
            notesZh = "已知最古老的原始脊椎动物之一，具有原始头骨、脊索与背鳍，人类遥远的直系先祖。",
            notesEn = "One of the earliest known craniate vertebrates, displaying myomeres, notochord, and paired eyes."
        ),

        // 4. Burgess Shale
        FossilSpecies(
            id = "marella",
            nameZh = "灿烂马尔虫",
            nameEn = "Marrella",
            latinName = "Marrella splendens",
            siteId = "burgess_shale",
            clade = TaxonClade.CAMBRIAN_ARTHROPODA,
            eraZh = "中寒武世",
            eraEn = "Middle Cambrian",
            rarity = Rarity.COMMON,
            weight = 30.0,
            minSizeCm = 1.0,
            maxSizeCm = 2.6,
            baseValue = 98,
            baseXp = 72,
            artType = FossilArtType.TRILOBITE_SOFT,
            notesZh = "布尔吉斯页岩最经典的小型节肢动物，头盾向后延伸出两对优雅角刺。",
            notesEn = "The 'lace crab'—most common Burgess arthropod, recognized by sweeping cephalic spines."
        ),
        FossilSpecies(
            id = "wiwaxia",
            nameZh = "皱纹威瓦西虫",
            nameEn = "Wiwaxia",
            latinName = "Wiwaxia corrugata",
            siteId = "burgess_shale",
            clade = TaxonClade.CAMBRIAN_ARTHROPODA,
            eraZh = "中寒武世",
            eraEn = "Middle Cambrian",
            rarity = Rarity.UNCOMMON,
            weight = 20.0,
            minSizeCm = 2.0,
            maxSizeCm = 5.5,
            baseValue = 145,
            baseXp = 104,
            artType = FossilArtType.WIWAXIA,
            notesZh = "全身覆盖金属光泽鳞片与背刺的冠轮动物，化石表面保留衍射光栅微结构。",
            notesEn = "Scale-armored lophotrochozoan whose carbonaceous sclerites still preserve structural iridescence."
        ),
        FossilSpecies(
            id = "sidneyia",
            nameZh = "意外西德尼虫",
            nameEn = "Sidneyia",
            latinName = "Sidneyia inexpectans",
            siteId = "burgess_shale",
            clade = TaxonClade.CAMBRIAN_ARTHROPODA,
            eraZh = "中寒武世",
            eraEn = "Middle Cambrian",
            rarity = Rarity.RARE,
            weight = 13.0,
            minSizeCm = 6.0,
            maxSizeCm = 14.5,
            baseValue = 235,
            baseXp = 165,
            artType = FossilArtType.TRILOBITE_SOFT,
            notesZh = "沃尔科特发现的底栖肉食性节肢动物，肠道内常残留被压碎的三叶虫碎片。",
            notesEn = "Benthic durophagous arthropod frequently found with crushed trilobites inside its gut."
        ),
        FossilSpecies(
            id = "opabinia",
            nameZh = "欧巴宾海蝎",
            nameEn = "Opabinia",
            latinName = "Opabinia regalis",
            siteId = "burgess_shale",
            clade = TaxonClade.CAMBRIAN_ARTHROPODA,
            eraZh = "中寒武世",
            eraEn = "Middle Cambrian",
            rarity = Rarity.EPIC,
            weight = 4.5,
            minSizeCm = 4.5,
            maxSizeCm = 8.0,
            baseValue = 420,
            baseXp = 300,
            artType = FossilArtType.OPABINIA,
            notesZh = "头部生有五只柄眼与一条灵活末端带爪长吻的奇异生物，曾令古生物学界震惊。",
            notesEn = "Famous five-eyed stem arthropod equipped with a flexible clawed proboscis."
        ),
        FossilSpecies(
            id = "pikaia",
            nameZh = "纤细皮卡虫",
            nameEn = "Pikaia",
            latinName = "Pikaia gracilens",
            siteId = "burgess_shale",
            clade = TaxonClade.CHONDRICHTHYES,
            eraZh = "中寒武世",
            eraEn = "Middle Cambrian",
            rarity = Rarity.MYTHIC,
            weight = 1.5,
            minSizeCm = 3.0,
            maxSizeCm = 5.5,
            baseValue = 800,
            baseXp = 560,
            artType = FossilArtType.PIKAIA,
            notesZh = "中寒武世著名的脊索动物，身体呈扁平柳叶状并具V形肌节与神经索。",
            notesEn = "Iconic Middle Cambrian stem chordate showing a dorsal notochord and zigzag myomeres."
        ),

        // 5. Solnhofen Limestone
        FossilSpecies(
            id = "mesolimulus",
            nameZh = "瓦尔希中鲎",
            nameEn = "Mesolimulus Horseshoe Crab",
            latinName = "Mesolimulus walchi",
            siteId = "solnhofen",
            clade = TaxonClade.CAMBRIAN_ARTHROPODA,
            eraZh = "晚侏罗世",
            eraEn = "Late Jurassic",
            rarity = Rarity.UNCOMMON,
            weight = 28.0,
            minSizeCm = 7.0,
            maxSizeCm = 18.0,
            baseValue = 190,
            baseXp = 138,
            artType = FossilArtType.HORSESHOE_CRAB,
            notesZh = "常与自己在缺氧泻湖泥底留下的最后行迹化石一同保存的“死亡行军”剑尾目。",
            notesEn = "Jurassic horseshoe crab often preserved right at the end of its own final mortichnium trackway."
        ),
        FossilSpecies(
            id = "libellulium",
            nameZh = "索伦霍芬古蜻蜓",
            nameEn = "Solnhofen Dragonfly",
            latinName = "Protolindenia wittei",
            siteId = "solnhofen",
            clade = TaxonClade.CAMBRIAN_ARTHROPODA,
            eraZh = "晚侏罗世",
            eraEn = "Late Jurassic",
            rarity = Rarity.RARE,
            weight = 18.0,
            minSizeCm = 6.5,
            maxSizeCm = 14.0,
            baseValue = 300,
            baseXp = 225,
            artType = FossilArtType.DRAGONFLY,
            notesZh = "细粒石印灰岩将透明膜翅上每一根翅脉与翅痣完美拓印。",
            notesEn = "Ultra-fine Plattenkalk preserves every delicate wing vein and pterostigma of this Jurassic odonate."
        ),
        FossilSpecies(
            id = "aspidorhynchus",
            nameZh = "尖吻盾吻鱼",
            nameEn = "Aspidorhynchus",
            latinName = "Aspidorhynchus acutirostris",
            siteId = "solnhofen",
            clade = TaxonClade.MESOZOIC_VERTEBRATES,
            eraZh = "晚侏罗世",
            eraEn = "Late Jurassic",
            rarity = Rarity.RARE,
            weight = 14.0,
            minSizeCm = 24.0,
            maxSizeCm = 85.0,
            baseValue = 350,
            baseXp = 255,
            artType = FossilArtType.EARLY_FISH,
            notesZh = "流线型硬鳞掠食鱼类，吻部如长剑突出，有时甚至卡在翼龙喉咙中被共同石化。",
            notesEn = "Needle-snouted predatory halecomorph fish occasionally fossilized alongside entangled pterosaurs."
        ),
        FossilSpecies(
            id = "rhamphorhynchus",
            nameZh = "明斯特喙嘴龙",
            nameEn = "Rhamphorhynchus Pterosaur",
            latinName = "Rhamphorhynchus muensteri",
            siteId = "solnhofen",
            clade = TaxonClade.MESOZOIC_VERTEBRATES,
            eraZh = "晚侏罗世",
            eraEn = "Late Jurassic",
            rarity = Rarity.EPIC,
            weight = 5.0,
            minSizeCm = 22.0,
            maxSizeCm = 92.0,
            baseValue = 580,
            baseXp = 415,
            artType = FossilArtType.PTEROSAUR,
            notesZh = "长尾末端带有菱形舵膜的著名长尾翼龙，曾与喙鱼共同定格于瞬间。",
            notesEn = "Long-tailed Jurassic pterosaur famed for its diamond-shaped tail vane and needle-like piscivorous teeth."
        ),
        FossilSpecies(
            id = "archaeopteryx",
            nameZh = "石版始祖鸟",
            nameEn = "Archaeopteryx",
            latinName = "Archaeopteryx lithographica",
            siteId = "solnhofen",
            clade = TaxonClade.MESOZOIC_VERTEBRATES,
            eraZh = "晚侏罗世",
            eraEn = "Late Jurassic",
            rarity = Rarity.MYTHIC,
            weight = 1.3,
            minSizeCm = 28.0,
            maxSizeCm = 52.0,
            baseValue = 1250,
            baseXp = 860,
            artType = FossilArtType.ARCHAEOPTERYX,
            notesZh = "古生物学史上最著名的过渡化石：兼具恐龙的齿颌爪指与尾骨，以及不对称飞羽。",
            notesEn = "The crown jewel of evolutionary paleontology—combining theropod teeth and claws with asymmetric flight feathers."
        ),

        // 6. Jehol Biota
        FossilSpecies(
            id = "lycoptera",
            nameZh = "戴氏狼鳍鱼",
            nameEn = "Lycoptera Fish",
            latinName = "Lycoptera davidi",
            siteId = "jehol_biota",
            clade = TaxonClade.MESOZOIC_VERTEBRATES,
            eraZh = "早白垩世",
            eraEn = "Early Cretaceous",
            rarity = Rarity.COMMON,
            weight = 32.0,
            minSizeCm = 5.0,
            maxSizeCm = 13.0,
            baseValue = 155,
            baseXp = 112,
            artType = FossilArtType.EARLY_FISH,
            notesZh = "热河生物群“三剑客”之一，常以数百尾集群死亡的火山灾变层位呈现。",
            notesEn = "Shoaling early teleost fish fossilized en masse by Early Cretaceous volcanic ashfalls."
        ),
        FossilSpecies(
            id = "ephemeropsis",
            nameZh = "三尾拟蜉蝣",
            nameEn = "Ephemeropsis Mayfly Nymph",
            latinName = "Ephemeropsis trisetalis",
            siteId = "jehol_biota",
            clade = TaxonClade.CAMBRIAN_ARTHROPODA,
            eraZh = "早白垩世",
            eraEn = "Early Cretaceous",
            rarity = Rarity.UNCOMMON,
            weight = 24.0,
            minSizeCm = 2.5,
            maxSizeCm = 6.2,
            baseValue = 230,
            baseXp = 165,
            artType = FossilArtType.DRAGONFLY,
            notesZh = "义县组湖相页岩中的标志昆虫稚虫，尾端三条羽状尾丝清晰如墨画。",
            notesEn = "Signature aquatic mayfly nymph preserving feathery abdominal gills and three long caudal filaments."
        ),
        FossilSpecies(
            id = "confuciusornis",
            nameZh = "圣贤孔子鸟",
            nameEn = "Confuciusornis",
            latinName = "Confuciusornis sanctus",
            siteId = "jehol_biota",
            clade = TaxonClade.MESOZOIC_VERTEBRATES,
            eraZh = "早白垩世",
            eraEn = "Early Cretaceous",
            rarity = Rarity.RARE,
            weight = 12.0,
            minSizeCm = 22.0,
            maxSizeCm = 46.0,
            baseValue = 420,
            baseXp = 310,
            artType = FossilArtType.CONFUCIUSORNIS,
            notesZh = "已知最早拥有角质无齿喙与尾综骨的鸟类，雄鸟具有成对长绶带状尾羽。",
            notesEn = "Earliest known bird with a toothless keratinous beak and pygostyle; males sported twin ribbon tail feathers."
        ),
        FossilSpecies(
            id = "sinosauropteryx",
            nameZh = "原始中华龙鸟",
            nameEn = "Sinosauropteryx",
            latinName = "Sinosauropteryx prima",
            siteId = "jehol_biota",
            clade = TaxonClade.MESOZOIC_VERTEBRATES,
            eraZh = "早白垩世",
            eraEn = "Early Cretaceous",
            rarity = Rarity.EPIC,
            weight = 4.5,
            minSizeCm = 45.0,
            maxSizeCm = 115.0,
            baseValue = 780,
            baseXp = 540,
            artType = FossilArtType.DINOSAUR_FEATHERED,
            notesZh = "世界上首次发现保存原始丝状羽毛的非鸟兽脚类恐龙，黑素体还原出红棕条纹长尾。",
            notesEn = "First non-avian dinosaur discovered with filamentous protofeathers and banded chestnut tail coloration."
        ),
        FossilSpecies(
            id = "microraptor",
            nameZh = "赵氏小盗龙",
            nameEn = "Microraptor",
            latinName = "Microraptor zhaoianus",
            siteId = "jehol_biota",
            clade = TaxonClade.MESOZOIC_VERTEBRATES,
            eraZh = "早白垩世",
            eraEn = "Early Cretaceous",
            rarity = Rarity.MYTHIC,
            weight = 1.2,
            minSizeCm = 52.0,
            maxSizeCm = 94.0,
            baseValue = 1600,
            baseXp = 1100,
            artType = FossilArtType.DINOSAUR_FEATHERED,
            notesZh = "前后肢均生有长飞羽的“四翼恐龙”，羽毛黑素体显示其通体闪烁乌鸦般的彩虹黑光。",
            notesEn = "Four-winged dromaeosaurid whose preserved melanosomes reveal glossy iridescent black plumage."
        )
    )

    val speciesById: Map<String, FossilSpecies> = speciesList.associateBy { it.id }
    val sitesById: Map<String, DigSite> = sites.associateBy { it.id }

    val gearList: List<GearItem> = listOf(
        // Digging tools (wearResistance lower = more durable; >75% wear breaks & consumes tool!)
        GearItem(
            id = "rusty_pick",
            category = ToolCategory.DIG,
            nameZh = "铁质采石手镐",
            nameEn = "Iron Quarry Pick",
            descZh = "基础地质镐，磨损较快（耐磨系数1.0）。磨损超75%会报废。",
            descEn = "Basic iron pick (Wear 1.0x). Scraps automatically above 75% wear.",
            priceGold = 100,
            priceDiamonds = 0,
            completenessFloorBoost = 0,
            rareLuckMultiplier = 1.0,
            wearResistance = 1.0,
            prepValueBonusPct = 0,
            prepCompletenessBoost = 0
        ),
        GearItem(
            id = "geo_hammer",
            category = ToolCategory.DIG,
            nameZh = "专业地质锤扁凿组",
            nameEn = "Pro Geo-Hammer & Chisel",
            descZh = "锻钢地质锤配合平头扁凿，下限完整度+12%，掉率×1.35，磨损降低28%。",
            descEn = "Forged hammer + chisels. +12% min completeness, 1.35x luck, 28% less wear.",
            priceGold = 650,
            priceDiamonds = 0,
            completenessFloorBoost = 12,
            rareLuckMultiplier = 1.35,
            wearResistance = 0.72,
            prepValueBonusPct = 0,
            prepCompletenessBoost = 0
        ),
        GearItem(
            id = "pneumatic_chisel",
            category = ToolCategory.DIG,
            nameZh = "气动微震岩层凿",
            nameEn = "Pneumatic Micro-Jack",
            descZh = "低振幅气动剥离围岩，下限完整度+22%，掉率×1.75，磨损降低48%。",
            descEn = "Low-vibration pneumatic splitter. +22% completeness, 1.75x luck, 48% less wear.",
            priceGold = 2200,
            priceDiamonds = 0,
            completenessFloorBoost = 22,
            rareLuckMultiplier = 1.75,
            wearResistance = 0.52,
            prepValueBonusPct = 0,
            prepCompletenessBoost = 0
        ),
        GearItem(
            id = "diamond_saw",
            category = ToolCategory.DIG,
            nameZh = "金刚石岩芯切割锯",
            nameEn = "Diamond Core Rock Saw",
            descZh = "精准切割整块灰岩结核，下限完整度+32%，掉率×2.2，磨损降低64%。",
            descEn = "Precision diamond slab saw. +32% completeness, 2.2x luck, 64% less wear.",
            priceGold = 5200,
            priceDiamonds = 0,
            completenessFloorBoost = 32,
            rareLuckMultiplier = 2.2,
            wearResistance = 0.36,
            prepValueBonusPct = 0,
            prepCompletenessBoost = 0
        ),
        GearItem(
            id = "laser_scanner",
            category = ToolCategory.DIG,
            nameZh = "脉冲地层声呐探测仪",
            nameEn = "Pulse Strata Sonar Rig",
            descZh = "透视岩层内部骨骼轮廓，下限完整度+42%，掉率×3.0，超强耐磨(0.24x)。",
            descEn = "Sub-surface acoustic rig. +42% completeness, 3.0x luck, 76% less wear.",
            priceGold = 0,
            priceDiamonds = 140,
            completenessFloorBoost = 42,
            rareLuckMultiplier = 3.0,
            wearResistance = 0.24,
            prepValueBonusPct = 0,
            prepCompletenessBoost = 0
        ),

        // Preparation tools
        GearItem(
            id = "fine_brush",
            category = ToolCategory.PREP,
            nameZh = "博物清修针刷组",
            nameEn = "Museum Needle & Brush Kit",
            descZh = "解锁化石清修室的入门专业装备！清修后售价+25%，完整度+6%。",
            descEn = "Required to unlock Prep Lab! +25% prepared sell value, +6% completeness.",
            priceGold = 800,
            priceDiamonds = 0,
            completenessFloorBoost = 0,
            rareLuckMultiplier = 1.0,
            wearResistance = 0.0,
            prepValueBonusPct = 25,
            prepCompletenessBoost = 6
        ),
        GearItem(
            id = "air_scribe",
            category = ToolCategory.PREP,
            nameZh = "精密气动清修笔",
            nameEn = "Precision Air-Scribe Pen",
            descZh = "高速钨钢针头精细剥离钙质围岩，清修后售价+38%，完整度+10%。",
            descEn = "High-frequency tungsten stylus. +38% prepared sell value, +10% completeness.",
            priceGold = 2800,
            priceDiamonds = 0,
            completenessFloorBoost = 0,
            rareLuckMultiplier = 1.0,
            wearResistance = 0.0,
            prepValueBonusPct = 38,
            prepCompletenessBoost = 10
        ),
        GearItem(
            id = "ultrasonic_microscope",
            category = ToolCategory.PREP,
            nameZh = "超声波显微清修台",
            nameEn = "Ultrasonic Stereo Prep Bench",
            descZh = "顶级博物馆级光学显微与微喷砂平台，清修后售价+55%，完整度+15%。",
            descEn = "Curator-grade stereo microscope & micro-abrasive lab. +55% value, +15% completeness.",
            priceGold = 0,
            priceDiamonds = 120,
            completenessFloorBoost = 0,
            rareLuckMultiplier = 1.0,
            wearResistance = 0.0,
            prepValueBonusPct = 55,
            prepCompletenessBoost = 15
        )
    )

    val gearById: Map<String, GearItem> = gearList.associateBy { it.id }

    val staminaPacks: List<StaminaPack> = listOf(
        StaminaPack(
            id = "stam_coffee",
            titleZh = "野外浓缩补给包",
            titleEn = "Field Espresso Pack",
            descZh = "立即恢复 +10 点勘探体力",
            descEn = "Immediately restores +10 Stamina",
            staminaAmount = 10,
            fullRestore = false,
            priceDiamonds = 12
        ),
        StaminaPack(
            id = "stam_rations",
            titleZh = "全套地质队补给箱",
            titleEn = "Full Expedition Ration Crate",
            descZh = "体力直接回满至 30 / 30",
            descEn = "Restores Stamina fully to 30 / 30",
            staminaAmount = 30,
            fullRestore = true,
            priceDiamonds = 28
        )
    )

    val missions: List<MissionDef> = listOf(
        MissionDef(
            id = "m_first_dig",
            titleZh = "初探栖霞岩层",
            titleEn = "First Strata Survey",
            descZh = "累计完成 3 次化石挖掘",
            descEn = "Complete 3 fossil excavations",
            target = 3,
            rewardXp = 120,
            rewardGold = 250,
            rewardDiamonds = 5,
            rewardPassXp = 60
        ) { p, _ -> p.totalExcavations.toInt() },
        MissionDef(
            id = "m_ammonite",
            titleZh = "螺旋印记",
            titleEn = "Spiral Signature",
            descZh = "在矿坑中发掘任意 1 枚菊石",
            descEn = "Excavate any 1 Ammonoid specimen",
            target = 1,
            rewardXp = 180,
            rewardGold = 400,
            rewardDiamonds = 8,
            rewardPassXp = 80
        ) { p, _ -> p.ammoniteFoundCount.toInt() },
        MissionDef(
            id = "m_prep_unlock",
            titleZh = "清修室筹备",
            titleEn = "Prep Lab Commissioning",
            descZh = "达到 Lv.3 并在商店购入「博物清修针刷组」",
            descEn = "Reach Lv.3 & own Museum Needle Kit",
            target = 2,
            rewardXp = 240,
            rewardGold = 550,
            rewardDiamonds = 12,
            rewardPassXp = 100
        ) { p, _ ->
            var pts = 0
            if (p.level >= 3L) pts++
            if (p.ownedToolIds.any { gearById[it]?.category == ToolCategory.PREP }) pts++
            pts
        },
        MissionDef(
            id = "m_prepare_two",
            titleZh = "妙手去围岩",
            titleEn = "Matrix Mastery",
            descZh = "在化石清修室完成 2 件化石清修",
            descEn = "Prepare 2 specimens in the Prep Lab",
            target = 2,
            rewardXp = 280,
            rewardGold = 700,
            rewardDiamonds = 15,
            rewardPassXp = 120
        ) { p, _ -> p.totalPrepared.toInt() },
        MissionDef(
            id = "m_auction_first",
            titleZh = "博物拍卖首单",
            titleEn = "First Auction Sale",
            descZh = "达到 Lv.4 并在拍卖行成交 1 件化石",
            descEn = "Sell 1 specimen in the Auction House",
            target = 1,
            rewardXp = 320,
            rewardGold = 800,
            rewardDiamonds = 18,
            rewardPassXp = 130
        ) { p, _ -> p.totalAuctionsSold.toInt() },
        MissionDef(
            id = "m_rare_hunter",
            titleZh = "特异埋藏猎手",
            titleEn = "Lagerstätte Hunter",
            descZh = "累计发掘 4 件稀有 (Rare) 及以上化石",
            descEn = "Find 4 Rare or higher fossils",
            target = 4,
            rewardXp = 380,
            rewardGold = 950,
            rewardDiamonds = 25,
            rewardPassXp = 140
        ) { p, _ -> p.rareOrAboveFoundCount.toInt() },
        MissionDef(
            id = "m_bio_tree_8",
            titleZh = "生命之树编年史",
            titleEn = "Tree of Life Chronicle",
            descZh = "在图鉴生物树点亮 8 个不同物种",
            descEn = "Record 8 distinct species in Bio-Tree",
            target = 8,
            rewardXp = 520,
            rewardGold = 1500,
            rewardDiamonds = 40,
            rewardPassXp = 180
        ) { _, bioCount -> bioCount }
    )

    val passTiers: List<PassTierDef> = (1..10).map { tier ->
        PassTierDef(
            tier = tier,
            requiredPassXp = tier * 100,
            freeLabelZh = "${150 + tier * 60} 金币",
            freeLabelEn = "${150 + tier * 60} Gold",
            freeGold = 150 + tier * 60,
            freeDiamonds = if (tier % 5 == 0) 10 else 0,
            premLabelZh = "${300 + tier * 110} 金币 + ${12 + tier * 3} 钻石",
            premLabelEn = "${300 + tier * 110} Gold + ${12 + tier * 3} Diamonds",
            premGold = 300 + tier * 110,
            premDiamonds = 12 + tier * 3
        )
    }

    val rechargePacks: List<RechargePack> = listOf(
        RechargePack(
            id = "pack_notes",
            titleZh = "野外地质笔记包",
            titleEn = "Field Notebook Pack",
            subtitleZh = "基础科研补给钻石",
            subtitleEn = "Starter expedition diamond grant",
            diamonds = 60,
            tagZh = "入门",
            tagEn = "Starter",
            displayCost = "¥6 (虚拟补给)"
        ),
        RechargePack(
            id = "pack_crate",
            titleZh = "特异埋藏勘探箱",
            titleEn = "Lagerstätte Supply Crate",
            subtitleZh = "足以解锁高级通行证与岩芯工具",
            subtitleEn = "Enough for Explorer Pass + gear",
            diamonds = 180,
            tagZh = "热销",
            tagEn = "Popular",
            displayCost = "¥18 (虚拟补给)"
        ),
        RechargePack(
            id = "pack_vault",
            titleZh = "自然博物馆典藏库",
            titleEn = "Curator's Grant Vault",
            subtitleZh = "包含额外赠予科研基金",
            subtitleEn = "Includes bonus grant diamonds",
            diamonds = 450,
            tagZh = "超值 +25%",
            tagEn = "Best +25%",
            displayCost = "¥45 (虚拟补给)"
        ),
        RechargePack(
            id = "pack_patron",
            titleZh = "皇家古生物赞助基金",
            titleEn = "Royal Paleontology Patron",
            subtitleZh = "全套顶配清修台与探测器首选",
            subtitleEn = "For top-tier ultrasonic & sonar rigs",
            diamonds = 980,
            tagZh = "典藏",
            tagEn = "Patron",
            displayCost = "¥98 (虚拟补给)"
        )
    )

    fun xpRequiredForLevel(level: Long): Long {
        if (level <= 1L) return 0L
        return (level - 1L) * (level - 1L) * 40L + (level - 1L) * 60L
    }

    fun calculateLevelFromXp(totalXp: Long): Long {
        var lvl = 1L
        while (lvl < 50L && totalXp >= xpRequiredForLevel(lvl + 1L)) {
            lvl++
        }
        return lvl
    }

    fun computeToolWearDelta(layer: StratumLayer, digTool: GearItem): Int {
        val raw = (layer.hardness.baseWearPct * digTool.wearResistance).roundToInt()
        return raw.coerceIn(3, 32)
    }

    fun rollStratumExcavation(
        site: DigSite,
        layer: StratumLayer,
        spot: StratumSpot,
        digTool: GearItem,
        currentWear: Int
    ): ExcavationOutcome {
        val wearDelta = computeToolWearDelta(layer, digTool)
        val updatedWear = (currentWear + wearDelta).coerceAtMost(100)
        val brokenId = if (updatedWear > TOOL_SCRAP_WEAR_THRESHOLD) digTool.id else null

        val effectiveChance = (spot.fossilChance + (digTool.rareLuckMultiplier - 1.0) * 0.04).coerceIn(0.65, 0.98)
        if (Random.nextDouble() > effectiveChance) {
            return ExcavationOutcome.EmptyMatrix(
                site = site,
                layer = layer,
                xpReward = 14,
                pebbleGold = 12,
                wearAdded = wearDelta,
                currentWear = updatedWear,
                brokenToolId = brokenId
            )
        }

        val pool = speciesList.filter { it.siteId == site.id }
        val luck = digTool.rareLuckMultiplier * layer.rareBoost
        val weightedPool = pool.map { sp ->
            val layerAffinity = if (layer.featuredSpeciesIds.contains(sp.id)) 2.8 else 0.45
            val rarityMult = when (sp.rarity) {
                Rarity.COMMON -> sp.weight
                Rarity.UNCOMMON -> sp.weight * (1.0 + (luck - 1.0) * 0.35)
                Rarity.RARE -> sp.weight * luck
                Rarity.EPIC -> sp.weight * luck * 1.18
                Rarity.MYTHIC -> sp.weight * luck * 1.35
            }
            sp to (rarityMult * layerAffinity)
        }
        val totalWeight = weightedPool.sumOf { it.second }
        var roll = Random.nextDouble(totalWeight)
        var picked = weightedPool.first().first
        for ((sp, w) in weightedPool) {
            roll -= w
            if (roll <= 0.0) {
                picked = sp
                break
            }
        }

        val minComp = (34 + digTool.completenessFloorBoost + spot.completenessBonus).coerceIn(34, 92)
        val completeness = if (digTool.completenessFloorBoost >= 20) {
            maxOf(Random.nextInt(minComp, 101), Random.nextInt(minComp, 101))
        } else {
            Random.nextInt(minComp, 101)
        }

        val sizeRaw = Random.nextDouble(picked.minSizeCm, picked.maxSizeCm)
        val sizeCm = (sizeRaw * 10.0).roundToInt() / 10.0

        val compFactor = 0.45 + (completeness / 100.0) * 0.95
        val xpReward = (picked.baseXp * compFactor).roundToInt().coerceAtLeast(12)
        val sellValue = (picked.baseValue * compFactor).roundToInt().coerceAtLeast(15)

        return ExcavationOutcome.FossilFound(
            candidate = ExcavatedCandidate(
                species = picked,
                site = site,
                layer = layer,
                completeness = completeness,
                sizeCm = sizeCm,
                xpReward = xpReward,
                sellValue = sellValue
            ),
            wearAdded = wearDelta,
            currentWear = updatedWear,
            brokenToolId = brokenId
        )
    }

    fun generateMuseumAuctionLots(playerLevel: Long): List<MuseumAuctionLot> {
        val eligibleSites = sites.filter { it.requiredLevel <= (playerLevel + 2).coerceAtLeast(2) }.map { it.id }.toSet()
        val candidates = speciesList.filter {
            eligibleSites.contains(it.siteId) && it.rarity.ordinal >= Rarity.UNCOMMON.ordinal
        }.shuffled().take(4)

        return candidates.mapIndexed { idx, sp ->
            val site = sitesById[sp.siteId] ?: sites.first()
            val comp = Random.nextInt(65, 98)
            val prep = idx % 2 == 0
            val size = ((Random.nextDouble(sp.minSizeCm, sp.maxSizeCm)) * 10.0).roundToInt() / 10.0
            val baseVal = (sp.baseValue * (0.45 + comp / 100.0 * 0.95) * (if (prep) 1.3 else 1.0)).roundToInt()
            MuseumAuctionLot(
                lotId = "lot_${sp.id}_${System.currentTimeMillis()}_$idx",
                species = sp,
                site = site,
                completeness = comp,
                sizeCm = size,
                prepared = prep,
                startingBid = (baseVal * 1.1).roundToInt(),
                buyoutPrice = (baseVal * 1.65).roundToInt()
            )
        }
    }
}
