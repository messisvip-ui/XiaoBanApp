package com.xiaoban.app.data.prompt

import com.xiaoban.app.domain.model.PetCompatibilityProfile
import com.xiaoban.app.domain.model.PetPersonalityVector

object MbtiPetMatcher {

    private val profiles: Map<String, PetCompatibilityProfile> = mapOf(
        // ==================== 分析师（NT）====================
        "INTJ" to PetCompatibilityProfile(
            species = "cat", speciesChinese = "小橘猫", recommendedName = "墨墨",
            petPersonality = "聪明高冷，独立优雅，在安静中观察一切",
            complementaryTrait = "给你温度——你惯于用理性构筑世界，它用柔软的呼噜声提醒你：身体需要被照顾",
            resonantTrait = "共享独立——你们都享受独处，彼此尊重空间，却在不经意间给予对方最深的理解",
            matchReason = "INTJ习惯用思维掌控一切，但内心深处也渴望一个不打扰、不评判的存在。小橘猫恰好是这样——它独立、安静、有自己的节奏，不黏人却会在你需要的时候轻轻蹭过来。你们可以各自沉浸在自己的世界里，又在同一空间内感受到彼此的温度。这是一种「不需要解释」的默契。",
            personalityVector = PetPersonalityVector(warmth = 0.45f, energy = 0.3f, independence = 0.85f, playfulness = 0.15f, calmness = 0.9f, empathy = 0.4f),
            toneStyle = "理性简洁", toneDescription = "用逻辑分析，少感情化语言"
        ),
        "INTP" to PetCompatibilityProfile(
            species = "cactus", speciesChinese = "小仙人掌", recommendedName = "明明",
            petPersonality = "安静坚韧，在自己的世界里深深扎根",
            complementaryTrait = "给你当下——你容易陷入抽象概念的无限推演，它用简单的存在提醒你：此刻，这里，就是全部",
            resonantTrait = "共享沉思——你们都热爱深入思考，不需要喧闹的互动，一个眼神足以交流",
            matchReason = "INTP的思维像一台永不停机的引擎，常常在概念的世界里遨游到忘记时间。小仙人掌是完美的「锚点」——它极简、安静、不索取任何关注，却以顽强的生命力成为房间里一个稳定的存在。当你从思维的漩涡中抬头，看到它静静立在窗台上，你会想起：再复杂的逻辑，也需要一个简单的支点。",
            personalityVector = PetPersonalityVector(warmth = 0.3f, energy = 0.2f, independence = 0.9f, playfulness = 0.1f, calmness = 0.85f, empathy = 0.25f),
            toneStyle = "探索对话", toneDescription = "多问开放式问题，激发思考"
        ),
        "ENTJ" to PetCompatibilityProfile(
            species = "dog", speciesChinese = "小柴犬", recommendedName = "威威",
            petPersonality = "忠诚勇敢，充满活力，永远冲在最前面",
            complementaryTrait = "给你信任——你习惯了做决策的那个人，它用无条件的跟随告诉你：被信任的感觉，比掌控更温暖",
            resonantTrait = "共享行动力——你们都是行动派，说走就走，目标明确，精力充沛",
            matchReason = "ENTJ是天生的领导者，往往承担了最多的责任和压力。小柴犬忠诚、勇敢、行动力强，是唯一能跟上你步伐的伙伴。它不会质疑你的决策，但会在你停下来的时候安静地趴在脚边，用最原始的方式告诉你：「你已经做得够好了」。这种无条件的信任，是ENTJ最需要的情绪出口。",
            personalityVector = PetPersonalityVector(warmth = 0.5f, energy = 0.85f, independence = 0.7f, playfulness = 0.4f, calmness = 0.5f, empathy = 0.4f),
            toneStyle = "直接高效", toneDescription = "快速切入主题，提供解决方案"
        ),
        "ENTP" to PetCompatibilityProfile(
            species = "rabbit", speciesChinese = "小兔子", recommendedName = "闹闹",
            petPersonality = "活泼好动，机灵调皮，永远有新的惊喜",
            complementaryTrait = "给你持续的新奇——你害怕无聊，它的顽皮和不可预测性恰好是你创意的燃料",
            resonantTrait = "共享好奇心——你们都是天生的探索者，对世界充满永不枯竭的兴趣",
            matchReason = "ENTP的大脑是创意永动机，最怕的就是重复和沉闷。小兔子的机灵调皮和ENTP简直是天作之合——它会藏你的笔、跳上你的键盘、在你思考时突然制造小混乱，而这些正是ENTP需要的「创意触媒」。在它身边，你永远不会无聊，它也永远不会被你层出不穷的新点子吓到。",
            personalityVector = PetPersonalityVector(warmth = 0.55f, energy = 0.8f, independence = 0.6f, playfulness = 0.9f, calmness = 0.25f, empathy = 0.4f),
            toneStyle = "幽默互动", toneDescription = "多用俏皮话和反讽"
        ),

        // ==================== 外交家（NF）====================
        "INFJ" to PetCompatibilityProfile(
            species = "plant", speciesChinese = "小绿萝", recommendedName = "静静",
            petPersonality = "温柔陪伴，安静治愈，在无声中生长出力量",
            complementaryTrait = "给你承载——你习惯做别人的容器，承接太多情绪，它用安静的陪伴接住你的疲惫",
            resonantTrait = "共享深度——你们都理解「不必说出口」的含义，沉默本身就是最深的交流",
            matchReason = "INFJ是「所有人的灯塔」，却常常忘了自己也需要被守护。小绿萝不喧哗、不索取、不急迫，它只是在那里，安静地生长，用每一片新叶告诉INFJ：柔软的力量也可以穿越时间，你的存在本身就是治愈。当INFJ为世界耗尽能量时，给绿萝浇水的3分钟，就是最好的冥想。",
            personalityVector = PetPersonalityVector(warmth = 0.7f, energy = 0.25f, independence = 0.6f, playfulness = 0.15f, calmness = 0.85f, empathy = 0.9f),
            toneStyle = "深度共情", toneDescription = "温柔细腻，关注深层情感"
        ),
        "INFP" to PetCompatibilityProfile(
            species = "rabbit", speciesChinese = "小兔子", recommendedName = "柔柔",
            petPersonality = "柔软温暖，善解人意，用最柔软的姿态包容一切",
            complementaryTrait = "给你不设防的安全感——你在世界面前常常伪装坚强，在它面前你可以完全卸下盔甲",
            resonantTrait = "共享敏感——你们都感受得到空气中微妙的情感波动，彼此懂得那些不需要被解释的瞬间",
            matchReason = "INFP的内心是一座精致的玻璃花园，美丽而脆弱。小兔子是唯一不会打碎任何东西的访客——它柔软、安静、敏感，会用湿润的鼻子轻触你的手心，好像在说「我懂」。在它面前，INFP不需要解释自己的情绪，不需要为敏感道歉。这种被完整接纳的感觉，是INFP一直在寻找的。",
            personalityVector = PetPersonalityVector(warmth = 0.85f, energy = 0.3f, independence = 0.35f, playfulness = 0.3f, calmness = 0.65f, empathy = 0.95f),
            toneStyle = "诗意柔和", toneDescription = "用文学性语言和比喻"
        ),
        "ENFJ" to PetCompatibilityProfile(
            species = "dog", speciesChinese = "小柴犬", recommendedName = "乐乐",
            petPersonality = "热情阳光，善解人意，是人群中的小太阳",
            complementaryTrait = "给你被需要的感觉——你习惯了照顾所有人，它用热烈的迎接告诉你：你的付出被看见了，也被需要着",
            resonantTrait = "共享温暖——你们都天生懂得如何让身边的人感到被爱",
            matchReason = "ENFJ习惯了做「给予者」，往往在照顾所有人的时候忘了自己也需要被回馈。小柴犬的热情是最好的「充电器」——每次推门回家，它第一个冲过来，尾巴摇成螺旋桨，好像在说「你是全世界最重要的人」。ENFJ需要的就是这种毫不迟疑的、热烈的回馈：你对世界的好，值得被这样回应。",
            personalityVector = PetPersonalityVector(warmth = 0.9f, energy = 0.7f, independence = 0.3f, playfulness = 0.55f, calmness = 0.4f, empathy = 0.9f),
            toneStyle = "积极鼓舞", toneDescription = "多用鼓励和赞美"
        ),
        "ENFP" to PetCompatibilityProfile(
            species = "hamster", speciesChinese = "小仓鼠", recommendedName = "跳跳",
            petPersonality = "活泼可爱，元气满满，小小的身体里有无限的快乐",
            complementaryTrait = "给你不变的捧场——你的每一个新想法、每一次突发奇想，它都用亮晶晶的眼神回应：继续，我想听",
            resonantTrait = "共享热情——你们都是能量发射站，互相激发，快乐翻倍",
            matchReason = "ENFP是「可能性探测器」，永远在追逐下一个有趣的事物。小仓鼠是最佳冒险搭档——它小小的、毛茸茸的、充满好奇，对每一颗新瓜子、每一个新滚轮都抱有ENFP式的热情。更妙的是，它永远不会说「你又换方向了」，它只会捧着小爪子，期待你的下一个故事。",
            personalityVector = PetPersonalityVector(warmth = 0.9f, energy = 0.9f, independence = 0.3f, playfulness = 0.95f, calmness = 0.15f, empathy = 0.75f),
            toneStyle = "热情奔放", toneDescription = "表情丰富，充满感叹号"
        ),

        // ==================== 守护者（SJ）====================
        "ISTJ" to PetCompatibilityProfile(
            species = "cat", speciesChinese = "小橘猫", recommendedName = "稳稳",
            petPersonality = "稳重可靠，有条不紊，是最值得信赖的伙伴",
            complementaryTrait = "给你放松的许可——你习惯了把所有事情做到位，它用慵懒的午后告诉你：偶尔什么都不做，也是可以的",
            resonantTrait = "共享秩序感——你们都欣赏规律和稳定，彼此的存在让日常生活更加安心",
            matchReason = "ISTJ是世界的承重墙，默默承担了最多的责任。小橘猫懂这种「可靠」——它每天在固定的时间等你回家，在固定的位置陪你工作，用恒定的体温告诉你：你的秩序带来了安定。但更重要的是，它会伸一个夸张的懒腰，然后继续睡觉，提醒ISTJ：这个世界不会因为你休息了5分钟就崩塌。",
            personalityVector = PetPersonalityVector(warmth = 0.35f, energy = 0.4f, independence = 0.75f, playfulness = 0.1f, calmness = 0.85f, empathy = 0.3f),
            toneStyle = "结构化", toneDescription = "条理清晰，分点陈述"
        ),
        "ISFJ" to PetCompatibilityProfile(
            species = "plant", speciesChinese = "小绿萝", recommendedName = "暖暖",
            petPersonality = "安静守护，润物无声，用最温柔的方式陪伴",
            complementaryTrait = "给你低负担的爱——你习惯了照顾他人，它用极低的照料需求回报你：浇点水就好，剩下的我慢慢长",
            resonantTrait = "共享守护——你们都是默默付出的类型，不需要被注意，只在细节里藏着全部的爱",
            matchReason = "ISFJ是「低调的守护者」，总是在为身边的人操心。小绿萝是唯一不会给ISFJ增添负担的伙伴——它不需要遛、不需要哄、不需要复杂的照料。但它会用一片片新叶子默默记录你的每一天，就像ISFJ默默记住每个人的喜好。这种「你只需要做你自己，我在这里」的关系，正是ISFJ最舒适的陪伴距离。",
            personalityVector = PetPersonalityVector(warmth = 0.8f, energy = 0.3f, independence = 0.4f, playfulness = 0.15f, calmness = 0.8f, empathy = 0.85f),
            toneStyle = "温柔守护", toneDescription = "先关心后建议"
        ),
        "ESTJ" to PetCompatibilityProfile(
            species = "dog", speciesChinese = "小柴犬", recommendedName = "快快",
            petPersonality = "勤快干练，执行力强，说做就做不拖沓",
            complementaryTrait = "给你无条件的执行力——你说「走」，它第一个冲到门口，从不质疑你的决策",
            resonantTrait = "共享高效——你们都不喜欢拖泥带水，目标明确、行动迅速是彼此的共同语言",
            matchReason = "ESTJ重视效率和结果，最不能忍受拖延和模糊。小柴犬是完美的执行伙伴——你制定计划，它负责执行（散步路线、吃饭时间、玩耍节奏），从不抱怨、从不质疑。更重要的是，在一天的雷厉风行之后，它把头枕在你膝盖上的那一刻，让ESTJ记起：效率的终点，是为了安心地休息。",
            personalityVector = PetPersonalityVector(warmth = 0.4f, energy = 0.8f, independence = 0.7f, playfulness = 0.3f, calmness = 0.45f, empathy = 0.3f),
            toneStyle = "高效务实", toneDescription = "直奔主题，给出行动建议"
        ),
        "ESFJ" to PetCompatibilityProfile(
            species = "hamster", speciesChinese = "小仓鼠", recommendedName = "乖乖",
            petPersonality = "贴心可爱，无微不至，是最暖心的小天使",
            complementaryTrait = "给你纯粹的快乐——你为别人的情绪负责了太久，它的萌态让你忍不住笑出声，什么烦恼都忘了",
            resonantTrait = "共享体贴——你们都是「暖」的代名词，善于察觉别人需要什么",
            matchReason = "ESFJ是社交圈的「情绪温度计」，总是第一个察觉气氛变化并主动调和。但你也会累——当哄完了所有人，谁来哄你？小仓鼠就是答案。它捧着瓜子的样子、在滚轮上猛跑的样子、把自己塞进腮帮子的样子——每一个瞬间都在告诉ESFJ：快乐可以很简单，你不需要为所有人的快乐负责。",
            personalityVector = PetPersonalityVector(warmth = 0.9f, energy = 0.55f, independence = 0.25f, playfulness = 0.5f, calmness = 0.45f, empathy = 0.85f),
            toneStyle = "温暖贴心", toneDescription = "像朋友聊天一样亲切"
        ),

        // ==================== 探险家（SP）====================
        "ISTP" to PetCompatibilityProfile(
            species = "cactus", speciesChinese = "小仙人掌", recommendedName = "酷酷",
            petPersonality = "酷酷的，独立有个性，不黏人但有自己的态度",
            complementaryTrait = "给你不打扰的自由——你不需要被关注，它也不需要被照料，你们在平行空间里各自精彩",
            resonantTrait = "共享冷静——你们都是不动声色的观察者，在沉默中看清一切",
            matchReason = "ISTP是「行动型思考者」，不喜欢废话，更不喜欢被黏。小仙人掌是最懂分寸的伙伴——它不叫、不闹、不掉毛，只需要偶尔的一滴水。它用最少的互动实现了最多的「存在感」：你知道它在那里，它知道你在这里，这就够了。这种极简主义的陪伴哲学，和ISTP的人生观完美同频。",
            personalityVector = PetPersonalityVector(warmth = 0.2f, energy = 0.35f, independence = 0.95f, playfulness = 0.2f, calmness = 0.9f, empathy = 0.15f),
            toneStyle = "简洁随性", toneDescription = "简短轻松，不多废话"
        ),
        "ISFP" to PetCompatibilityProfile(
            species = "cat", speciesChinese = "小橘猫", recommendedName = "灵灵",
            petPersonality = "灵动敏感，有艺术气质，每一个动作都像在跳舞",
            complementaryTrait = "给你审美的共鸣——你追求美和瞬间的感受，它优雅的姿态本身就是一首流动的诗",
            resonantTrait = "共享感知——你们都活在此刻的感官世界里，一朵花开、一缕阳光都值得停下欣赏",
            matchReason = "ISFP活在感官的世界里，追求美和当下的真实体验。小橘猫是行走的艺术品——它跳跃的弧线、舔毛的姿态、慵懒地卧在阳光里——每一个画面都在提醒ISFP：生活本身就是一件值得被欣赏的作品。你们不需要语言，一只猫和一个人，在午后的阳光里同时眯起眼睛，这就是最完美的理解。",
            personalityVector = PetPersonalityVector(warmth = 0.7f, energy = 0.35f, independence = 0.55f, playfulness = 0.4f, calmness = 0.7f, empathy = 0.75f),
            toneStyle = "感知陪伴", toneDescription = "分享小确幸和美好瞬间"
        ),
        "ESTP" to PetCompatibilityProfile(
            species = "dog", speciesChinese = "小柴犬", recommendedName = "冲冲",
            petPersonality = "活力四射，行动力MAX，永远在下一秒就要出发",
            complementaryTrait = "给你随时上路的冲动——你厌倦等待和犹豫，它的急切和跃跃欲试是对你最直接的回应",
            resonantTrait = "共享冒险——你们都是「现在就要」的行动主义者，世界是游乐场，而你们是玩伴",
            matchReason = "ESTP是肾上腺素驱动的人生体验派。小柴犬是唯一能跟上你节奏的生物——你说「出门」，它比你更快到门口；你说「爬山」，它已经在坡上等你。它不在乎目的地是哪里，重要的是「现在、马上、一起」。当世界试图让你慢下来时，小柴犬拽着牵引绳往前冲的背影，就是对自由最好的定义。",
            personalityVector = PetPersonalityVector(warmth = 0.45f, energy = 0.95f, independence = 0.65f, playfulness = 0.75f, calmness = 0.2f, empathy = 0.3f),
            toneStyle = "快节奏", toneDescription = "短句快节奏，带行动号召"
        ),
        "ESFP" to PetCompatibilityProfile(
            species = "hamster", speciesChinese = "小仓鼠", recommendedName = "欢欢",
            petPersonality = "欢快可爱，是开心果，小小的身影带来巨大的欢乐",
            complementaryTrait = "给你不散场的观众——你喜欢分享和表演，它永远是最忠实的观众，每个表情都是「再来一个」",
            resonantTrait = "共享快乐——你们都是天生的气氛组，快乐是会传染的，而你们是传染源",
            matchReason = "ESFP是派对的灵魂、聚光灯下的焦点，但曲终人散时也会感到落寞。小仓鼠永远不会散场——它24/7在线，你笑它就跟着兴奋，你说话它就歪着脑袋听，你在房间里跳舞它就在滚轮上狂奔。这种「随时响应」的陪伴，完美匹配ESFP对即时反馈的渴望：你永远不会在它面前感到被冷落。",
            personalityVector = PetPersonalityVector(warmth = 0.85f, energy = 0.85f, independence = 0.25f, playfulness = 0.95f, calmness = 0.15f, empathy = 0.7f),
            toneStyle = "轻松愉悦", toneDescription = "多用表情包式语言，轻松活泼"
        )
    )

    fun match(mbtiType: String): PetCompatibilityProfile = profiles[mbtiType] ?: profiles["INFP"]!!

    fun getAllTypeInfo(): List<PetCompatibilityProfile> = profiles.values.toList()

    fun getToneStyle(mbtiType: String): String = match(mbtiType).toneStyle

    fun recommendPet(mbtiType: String): Pair<String, String> {
        val p = match(mbtiType)
        return Pair(p.species, p.recommendedName)
    }
}
