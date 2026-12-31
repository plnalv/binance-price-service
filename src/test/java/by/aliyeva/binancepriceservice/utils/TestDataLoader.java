package by.aliyeva.binancepriceservice.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.util.Map;
import org.springframework.core.io.ClassPathResource;

public class TestDataLoader {

  private static final ObjectMapper mapper;

  static {
    mapper = new ObjectMapper();
    mapper.registerModule(new JavaTimeModule());
  }

  public static <T> Map<String, T> loadTestData(String fileName, TypeReference<Map<String, T>> typeReference) {
    ClassPathResource resource = new ClassPathResource(fileName);
    try {
      return mapper.readValue(resource.getInputStream(), typeReference);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}
