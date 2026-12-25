package lt.pavilonis.canteen;

import lt.pavilonis.canteen.dto.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@Service
public class UserRequestService {

   private final String url;
   private final RestClient restClient;

   @Autowired
   public UserRequestService(@Value("${api.uri}") String url,
                             @Value("${api.auth.username}") String username,
                             @Value("${api.auth.password}") String password) {
      this(url, createRestClientBuilder(username, password).build());
   }

   UserRequestService(String url, RestClient restClient) {
      this.url = url;
      this.restClient = restClient;
   }

   public ResponseEntity<User> requestUser(String barcode) {

      URI uri = UriComponentsBuilder.fromUriString(url)
            .pathSegment(barcode)
            .build()
            .toUri();

      return restClient.get().uri(uri).retrieve().toEntity(User.class);
   }

   static RestClient.Builder createRestClientBuilder(String username, String password) {
      return RestClient.builder()
            .configureMessageConverters(converters -> converters.disableDefaults()
                  .withJsonConverter(new JacksonJsonHttpMessageConverter()))
            .defaultHeaders(headers -> {
               headers.setBasicAuth(username, password);
               headers.setAccept(List.of(MediaType.APPLICATION_JSON));
            })
            .defaultStatusHandler(CustomResponseErrorHandler::isExpected, (request, response) -> {});
   }
}
