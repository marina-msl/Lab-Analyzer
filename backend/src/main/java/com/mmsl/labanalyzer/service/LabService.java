package com.mmsl.labanalyzer.service;

import com.mmsl.labanalyzer.domain.ExamResult;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LabService {

    private final ChatClient chatClient;

    public LabService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public List<ExamResult> analyze(String fileContent) {
        return chatClient.prompt()
                .user(u -> u.text("""
                        Analise o seguinte resultado de exame laboratorial.
                        Extraia todos os exames encontrados e retorne uma lista estruturada.
                        Para cada exame, identifique:
                        - examName: nome do exame
                        - result: resultado do exame (valor + unidade, se houver)
                        - reference: valor de referência indicado no laudo

                        Conteúdo do arquivo:
                        {content}
                        """)
                        .param("content", fileContent))
                .call()
                .entity(new ParameterizedTypeReference<List<ExamResult>>() {});
    }
}
