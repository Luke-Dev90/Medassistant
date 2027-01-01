package com.lukedev90.medassistant.service;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class DocumentIngestionService {
    private final VectorStore googleVectorStore;
    private final VectorStore ollamaVectorStore;

    @Value("classpath:/docs/farmacologia-ibuprofeno.pdf")
    private Resource ibuprofenDocs;

    @Value("classpath:/docs/guia-hipertension-medassistant.pdf")
    private Resource hypertensionDocs;

    @Value("classpath:/docs/protocolo-atencion-cardiovascular.pdf")
    private Resource cardiovascularDocs;

    public DocumentIngestionService(
            @Qualifier("googleVectorStore") VectorStore googleVectorStore,
            @Qualifier("ollamaVectorStore") VectorStore ollamaVectorStore
    ) {
        this.googleVectorStore = googleVectorStore;
        this.ollamaVectorStore = ollamaVectorStore;
    }

    @PostConstruct
    public void ingest(){
        log.info("Init ingest documents");

        List<Document> allDocuments = new ArrayList<>();
        allDocuments.addAll(readDocument(ibuprofenDocs));
        allDocuments.addAll(readDocument(hypertensionDocs));
        allDocuments.addAll(readDocument(cardiovascularDocs));
        TokenTextSplitter splitter = TokenTextSplitter
                .builder()
                .withChunkSize(800)
                .withMaxNumChunks(1000)
                .build();

        List<Document> chunks = splitter.apply(allDocuments);
        log.info("Split documents size {}",chunks.size());

        log.info("Ingest in google vector store");
        googleVectorStore.add(chunks);
        log.info("Ingest in ollama vector store");
        ollamaVectorStore.add(chunks);
    }
    private List<Document> readDocument(Resource resource){
        log.info("reading document:{}", resource.getFilename());
        TikaDocumentReader reader = new TikaDocumentReader(resource);
        return reader.get();
    }
}
