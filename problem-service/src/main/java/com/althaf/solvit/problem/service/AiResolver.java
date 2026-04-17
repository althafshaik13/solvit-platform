package com.althaf.solvit.problem.service;

import com.althaf.solvit.problem.enums.ProblemCategory;
import org.springframework.stereotype.Component;
import java.util.Map;

/**
 * Rule-based AI resolver that generates actionable steps for common problems.
 * Can be upgraded to call OpenAI/Gemini API by replacing the rule map with an API call.
 */
@Component
public class AiResolver {

    private static final Map<ProblemCategory, String> STEPS = Map.ofEntries(
        Map.entry(ProblemCategory.PLUMBING,
            "1. Turn off the main water valve immediately.\n" +
            "2. Place buckets/towels to contain the leak.\n" +
            "3. Take a photo of the affected area.\n" +
            "4. Do NOT use any electrical appliances near the water.\n" +
            "5. Solver is on the way — keep the area clear."),

        Map.entry(ProblemCategory.ELECTRICAL,
            "1. Turn off the main circuit breaker immediately.\n" +
            "2. Do NOT touch any exposed wires.\n" +
            "3. Open windows for ventilation if there is a burning smell.\n" +
            "4. Keep children and pets away from the area.\n" +
            "5. Solver is on the way — do not attempt any fixes yourself."),

        Map.entry(ProblemCategory.VEHICLE_BREAKDOWN,
            "1. Move your vehicle to the roadside and switch on hazard lights.\n" +
            "2. Place a warning triangle 50 metres behind the vehicle.\n" +
            "3. Do NOT stand behind the vehicle on the road.\n" +
            "4. Note your exact location / nearest landmark.\n" +
            "5. Solver is on the way — stay inside the vehicle if safe."),

        Map.entry(ProblemCategory.LEGAL,
            "1. Do NOT sign any documents until legal advice is received.\n" +
            "2. Gather all relevant documents and keep them safe.\n" +
            "3. Write down a timeline of events while memory is fresh.\n" +
            "4. Do NOT discuss the matter with the opposite party.\n" +
            "5. Legal solver will contact you shortly."),

        Map.entry(ProblemCategory.MEDICAL_ADVICE,
            "1. If it is an emergency, call 108 immediately.\n" +
            "2. Note all symptoms and when they started.\n" +
            "3. List any medications currently being taken.\n" +
            "4. Do NOT self-medicate without advice.\n" +
            "5. Medical advisor will review and respond shortly."),

        Map.entry(ProblemCategory.NETWORK_INTERNET,
            "1. Restart your router by unplugging for 30 seconds.\n" +
            "2. Check if other devices are also affected.\n" +
            "3. Note your ISP name and account number.\n" +
            "4. Try connecting via mobile hotspot as a temporary fix.\n" +
            "5. Network solver will diagnose and assist shortly."),

        Map.entry(ProblemCategory.APPLIANCE_REPAIR,
            "1. Unplug the appliance from the power socket immediately.\n" +
            "2. Do NOT attempt to open or repair it yourself.\n" +
            "3. Note the brand, model number (usually on back/bottom).\n" +
            "4. Check if it is still under warranty.\n" +
            "5. Repair solver is on the way.")
    );

    public String generateSteps(ProblemCategory category) {
        return STEPS.getOrDefault(category,
            "1. Stay calm and assess the situation.\n" +
            "2. Ensure your safety first.\n" +
            "3. Document the problem with photos if possible.\n" +
            "4. Keep the area clear for the solver.\n" +
            "5. Solver has been notified and will reach out shortly.");
    }
}
