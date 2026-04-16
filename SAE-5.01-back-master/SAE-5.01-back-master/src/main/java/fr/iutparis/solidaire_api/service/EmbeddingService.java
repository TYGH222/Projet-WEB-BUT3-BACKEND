package fr.iutparis.solidaire_api.service;

import ai.djl.ModelException;
import ai.djl.inference.Predictor;
import ai.djl.repository.zoo.Criteria;
import ai.djl.repository.zoo.ZooModel;
import ai.djl.training.util.ProgressBar;
import ai.djl.translate.TranslateException;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class EmbeddingService {

    private static final Logger logger = LoggerFactory.getLogger(EmbeddingService.class);
    
    private ZooModel<String, float[]> model;
    private Predictor<String, float[]> predictor;

    @PostConstruct
    public void init() {
        try {
            logger.info("Loading AI Model: sentence-transformers/paraphrase-multilingual-MiniLM-L12-v2...");
            
            // Criteria to load the model
            Criteria<String, float[]> criteria = Criteria.builder()
                    .setTypes(String.class, float[].class)
                    .optModelUrls("djl://ai.djl.huggingface.pytorch/sentence-transformers/paraphrase-multilingual-MiniLM-L12-v2")
                    .optEngine("PyTorch")
                    .optProgress(new ProgressBar())
                    .build();

            this.model = criteria.loadModel();
            this.predictor = model.newPredictor();
            
            logger.info("AI Model loaded successfully!");
            
        } catch (IOException | ModelException e) {
            logger.error("Failed to load AI model", e);
            throw new RuntimeException("Failed to load AI model", e);
        }
    }

    public float[] embed(String text) {
        if (predictor == null) {
            throw new IllegalStateException("AI Model is not initialized");
        }
        try {
            return predictor.predict(text);
        } catch (TranslateException e) {
            logger.error("Error generating embedding for text: {}", text, e);
            throw new RuntimeException("Error generating embedding", e);
        }
    }
    
    @PreDestroy
    public void close() {
        if (predictor != null) {
            predictor.close();
        }
        if (model != null) {
            model.close();
        }
    }
}
