package com.dxm.contentai.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class EmbeddingService {

    private static final Logger log = LoggerFactory.getLogger(EmbeddingService.class);

    public void tryStoreEmbeddings(Long recordId, String question, String answer) {
        log.debug("Embedding is reserved for later RAG. recordId={}, questionLength={}, answerLength={}",
                recordId, question.length(), answer == null ? 0 : answer.length());
    }
}
