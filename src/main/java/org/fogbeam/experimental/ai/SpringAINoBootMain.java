package org.fogbeam.experimental.ai;

import java.io.IOException;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingManager;

public class SpringAINoBootMain
{
    public static void main( String[] args )
    {
        System.out.println( "Spring AI No Boot" );

        var openAiApi = OpenAiApi.builder()
            .apiKey( System.getenv("OPENAI_API_KEY") )
            .build();
        
        var openAiChatOptions = OpenAiChatOptions.builder()
            .model("gpt-4o")
            .temperature(0.4)
            .maxTokens(200)
            .build();

        var toolCallingManager = ToolCallingManager.builder().build();

        var retryTemplate = RetryTemplate.builder()
            .maxAttempts(3)
            .fixedBackoff(1000) // 1 second
            .retryOn(IOException.class) // Retry on specific exceptions
            .build();

        var observationRegistry = ObservationRegistry.create();
        
        var chatModel = new OpenAiChatModel(openAiApi, openAiChatOptions, toolCallingManager, retryTemplate, observationRegistry );
        
        ChatResponse response = chatModel.call(new Prompt("Generate the names of 5 famous pirates."));

        System.out.println( "Response: " + response.getResult().getOutput().getText() ); 
        
    }
}
