package com.fintech.assistant.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AIService {

    @Value("${ai.huggingface.api-key:}")
    private String apiKey;

    @Value("${ai.huggingface.api-url}")
    private String apiUrl;

    private final WebClient.Builder webClientBuilder;

    public String generateResponse(String message, String language) {
        // If no API key, use rule-based responses
        if (apiKey == null || apiKey.isEmpty()) {
            return generateRuleBasedResponse(message, language);
        }

        try {
            // Call Hugging Face API
            WebClient webClient = webClientBuilder.baseUrl(apiUrl).build();

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("inputs", buildPrompt(message, language));
            requestBody.put("parameters", Map.of("max_new_tokens", 250, "temperature", 0.7));

            Map<String, Object> response = webClient.post()
                    .uri("/meta-llama/Llama-2-7b-chat-hf")
                    .header("Authorization", "Bearer " + apiKey)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            return extractResponseFromAPI(response);
        } catch (Exception e) {
            log.error("Error calling AI API: {}", e.getMessage());
            return generateRuleBasedResponse(message, language);
        }
    }

    private String buildPrompt(String message, String language) {
        String languageContext = switch (language) {
            case "FRENCH" -> "Réponds en français.";
            case "ARABIC" -> "أجب باللغة العربية.";
            case "MOROCCAN_DARIJA" -> "جاوب بالدارجة المغربية.";
            default -> "Respond in English.";
        };

        return String.format("""
                You are a helpful financial assistant for rural banking inclusion.
                %s

                User question: %s

                Provide practical financial advice focusing on savings, budgeting, and loan eligibility.
                """, languageContext, message);
    }

    private String extractResponseFromAPI(Map<String, Object> response) {
        // Extract generated text from Hugging Face response
        if (response != null && response.containsKey("generated_text")) {
            return (String) response.get("generated_text");
        }
        return "Je suis désolé, je ne peux pas répondre pour le moment.";
    }

    private String generateRuleBasedResponse(String message, String language) {
        String lowerMessage = message.toLowerCase();

        // Intent detection
        if (lowerMessage.contains("prêt") || lowerMessage.contains("loan") || lowerMessage.contains("قرض")) {
            return getRuleBasedLoanAdvice(language);
        } else if (lowerMessage.contains("épargne") || lowerMessage.contains("saving")
                || lowerMessage.contains("ادخار")) {
            return getRuleBasedSavingsAdvice(language);
        } else if (lowerMessage.contains("budget") || lowerMessage.contains("الميزانية")) {
            return getRuleBasedBudgetAdvice(language);
        } else {
            return getRuleBasedGeneralAdvice(language);
        }
    }

    private String getRuleBasedLoanAdvice(String language) {
        return switch (language) {
            case "FRENCH" ->
                "Pour obtenir un prêt, il est important d'avoir :\n" +
                        "1. Un revenu stable et régulier\n" +
                        "2. Un bon historique de remboursement\n" +
                        "3. Une épargne préalable (10-20% du montant demandé)\n" +
                        "4. Un objectif clair pour l'utilisation du prêt\n\n" +
                        "Je peux vous aider à évaluer votre éligibilité. Souhaitez-vous plus d'informations ?";
            case "ARABIC" ->
                "للحصول على قرض، من المهم أن يكون لديك:\n" +
                        "1. دخل ثابت ومنتظم\n" +
                        "2. سجل جيد في السداد\n" +
                        "3. مدخرات مسبقة (10-20٪ من المبلغ المطلوب)\n" +
                        "4. هدف واضح لاستخدام القرض\n\n" +
                        "يمكنني مساعدتك في تقييم أهليتك. هل تريد المزيد من المعلومات؟";
            case "MOROCCAN_DARIJA" ->
                "باش تاخد قرض، خصك:\n" +
                        "1. مدخول ثابت\n" +
                        "2. تاريخ مزيان فالخلاص\n" +
                        "3. فلوس محطوطة (10-20% من المبلغ لي بغيتي)\n" +
                        "4. هدف واضح علاش غادي تستعمل القرض\n\n" +
                        "نقدر نعاونك تشوف واش انت مؤهل. بغيتي معلومات زيادة؟";
            default ->
                "To obtain a loan, you need:\n" +
                        "1. Stable and regular income\n" +
                        "2. Good repayment history\n" +
                        "3. Prior savings (10-20% of requested amount)\n" +
                        "4. Clear purpose for the loan\n\n" +
                        "I can help assess your eligibility. Would you like more information?";
        };
    }

    private String getRuleBasedSavingsAdvice(String language) {
        return switch (language) {
            case "FRENCH" ->
                "Voici mes conseils pour bien épargner :\n" +
                        "1. Fixez-vous un objectif d'épargne mensuel (même petit)\n" +
                        "2. Mettez de côté 10-20% de vos revenus\n" +
                        "3. Créez un fonds d'urgence équivalent à 3 mois de dépenses\n" +
                        "4. Suivez vos dépenses régulièrement\n\n" +
                        "Souhaitez-vous que je vous aide à créer un plan d'épargne ?";
            case "ARABIC" ->
                "إليك نصائحي للادخار الجيد:\n" +
                        "1. حدد هدف ادخار شهري (حتى لو كان صغيرا)\n" +
                        "2. احفظ 10-20٪ من دخلك\n" +
                        "3. أنشئ صندوق طوارئ يعادل 3 أشهر من النفقات\n" +
                        "4. تتبع نفقاتك بانتظام\n\n" +
                        "هل تريد مني مساعدتك في إنشاء خطة ادخار؟";
            case "MOROCCAN_DARIJA" ->
                "هادي نصايح باش تحط فلوس مزيان:\n" +
                        "1. حدد هدف يكون عندك كل شهر (حتى لو قليل)\n" +
                        "2. حط جنب 10-20% من فلوسك\n" +
                        "3. وجد فلوس للحالات الطارئة = 3 شهور من المصاريف\n" +
                        "4. تبع المصاريف ديالك\n\n" +
                        "بغيتي نعاونك تدير خطة للادخار؟";
            default ->
                "Here's my advice for saving well:\n" +
                        "1. Set a monthly savings goal (even if small)\n" +
                        "2. Save 10-20% of your income\n" +
                        "3. Create an emergency fund equal to 3 months of expenses\n" +
                        "4. Track your expenses regularly\n\n" +
                        "Would you like me to help you create a savings plan?";
        };
    }

    private String getRuleBasedBudgetAdvice(String language) {
        return switch (language) {
            case "FRENCH" ->
                "Pour gérer votre budget efficacement :\n" +
                        "1. Listez toutes vos sources de revenus\n" +
                        "2. Notez toutes vos dépenses mensuelles\n" +
                        "3. Catégorisez vos dépenses (nourriture, transport, etc.)\n" +
                        "4. Identifiez où vous pouvez réduire\n" +
                        "5. Suivez la règle 50/30/20 : 50% besoins, 30% envies, 20% épargne\n\n" +
                        "Voulez-vous que je vous aide à créer votre budget ?";
            case "ARABIC" ->
                "لإدارة ميزانيتك بفعالية:\n" +
                        "1. اسرد جميع مصادر دخلك\n" +
                        "2. سجل جميع نفقاتك الشهرية\n" +
                        "3. صنف نفقاتك (طعام، نقل، إلخ.)\n" +
                        "4. حدد أين يمكنك التقليل\n" +
                        "5. اتبع قاعدة 50/30/20: 50٪ احتياجات، 30٪ رغبات، 20٪ ادخار\n\n" +
                        "هل تريد مني مساعدتك في إنشاء ميزانيتك؟";
            default ->
                "To manage your budget effectively:\n" +
                        "1. List all your income sources\n" +
                        "2. Record all your monthly expenses\n" +
                        "3. Categorize your expenses (food, transport, etc.)\n" +
                        "4. Identify where you can reduce\n" +
                        "5. Follow the 50/30/20 rule: 50% needs, 30% wants, 20% savings\n\n" +
                        "Would you like me to help you create your budget?";
        };
    }

    private String getRuleBasedGeneralAdvice(String language) {
        return switch (language) {
            case "FRENCH" ->
                "Bonjour ! Je suis votre assistant financier. Je peux vous aider avec :\n" +
                        "💰 Évaluation d'éligibilité aux prêts\n" +
                        "🏦 Conseils d'épargne\n" +
                        "📊 Planification budgétaire\n" +
                        "💡 Recommandations financières personnalisées\n\n" +
                        "Comment puis-je vous aider aujourd'hui ?";
            case "ARABIC" ->
                "مرحبا! أنا مساعدك المالي. يمكنني مساعدتك في:\n" +
                        "💰 تقييم الأهلية للقروض\n" +
                        "🏦 نصائح الادخار\n" +
                        "📊 تخطيط الميزانية\n" +
                        "💡 توصيات مالية مخصصة\n\n" +
                        "كيف يمكنني مساعدتك اليوم؟";
            case "MOROCCAN_DARIJA" ->
                "سلام! أنا المساعد المالي ديالك. نقدر نعاونك فـ:\n" +
                        "💰 تشوف واش مؤهل للقرض\n" +
                        "🏦 نصايح للادخار\n" +
                        "📊 تنظيم الميزانية\n" +
                        "💡 نصايح مالية خاصة بيك\n\n" +
                        "كيفاش نقدر نعاونك اليوم؟";
            default ->
                "Hello! I'm your financial assistant. I can help you with:\n" +
                        "💰 Loan eligibility assessment\n" +
                        "🏦 Savings advice\n" +
                        "📊 Budget planning\n" +
                        "💡 Personalized financial recommendations\n\n" +
                        "How can I help you today?";
        };
    }

    public String detectIntent(String message) {
        String lowerMessage = message.toLowerCase();

        if (lowerMessage.contains("prêt") || lowerMessage.contains("loan") || lowerMessage.contains("قرض")) {
            return "LOAN_INQUIRY";
        } else if (lowerMessage.contains("épargne") || lowerMessage.contains("saving")
                || lowerMessage.contains("ادخار")) {
            return "SAVINGS_INQUIRY";
        } else if (lowerMessage.contains("budget") || lowerMessage.contains("الميزانية")) {
            return "BUDGET_INQUIRY";
        } else if (lowerMessage.contains("transaction") || lowerMessage.contains("معاملة")) {
            return "TRANSACTION_INQUIRY";
        } else {
            return "GENERAL_INQUIRY";
        }
    }

    public Double calculateConfidence(String message) {
        // Simple confidence calculation based on message length and keywords
        double confidence = 0.5;

        if (message.length() > 20) {
            confidence += 0.2;
        }

        String[] financialKeywords = { "prêt", "loan", "قرض", "épargne", "saving", "budget", "money", "argent" };
        for (String keyword : financialKeywords) {
            if (message.toLowerCase().contains(keyword)) {
                confidence += 0.1;
                break;
            }
        }

        return Math.min(confidence, 0.95);
    }
}
