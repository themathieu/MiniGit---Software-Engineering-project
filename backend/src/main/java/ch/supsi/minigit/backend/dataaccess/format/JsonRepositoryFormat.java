package ch.supsi.minigit.backend.dataaccess.format;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Repository;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.Objects;

// The file format of a repository: a whole repository to JSON and back.
// filesystem and database use it
public final class JsonRepositoryFormat {

    private final ObjectMapper mapper = JsonMapper.builder()
            .addModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .serializationInclusion(JsonInclude.Include.NON_NULL)
            .build();

    public String toJson(Repository repository) throws DomainException {
        try {
            return mapper.writeValueAsString(RepositoryDocumentMapper.toDocument(repository));
        } catch (JsonProcessingException e) {
            throw new DomainException(RepositoryDocument.INVALID_KEY);
        }
    }

    public Repository fromJson(String json) throws DomainException {
        Objects.requireNonNull(json, "json cannot be null");
        try {
            return RepositoryDocumentMapper.toRepository(mapper.readValue(json, RepositoryDocument.class));
        } catch (JsonProcessingException | DomainException e) {
            throw new DomainException(RepositoryDocument.INVALID_KEY);
        }
    }

}
