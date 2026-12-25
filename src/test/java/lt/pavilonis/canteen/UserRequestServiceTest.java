package lt.pavilonis.canteen;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class UserRequestServiceTest {

   @Test
   void retainsExpectedStatusAndDeserializesBody() {
      var builder = UserRequestService.createRestClientBuilder("user", "password");
      var server = MockRestServiceServer.bindTo(builder).build();
      var service = new UserRequestService("https://example.test/eating", builder.build());
      server.expect(requestTo("https://example.test/eating/123"))
            .andExpect(header("Authorization", "Basic dXNlcjpwYXNzd29yZA=="))
            .andRespond(withStatus(HttpStatus.FORBIDDEN)
                  .contentType(MediaType.APPLICATION_JSON)
                  .body("{\"name\":\"Example\",\"eating\":null,\"grade\":\"1\",\"base16photo\":null}"));
      var response = service.requestUser("123");
      assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
      assertNotNull(response.getBody());
      assertEquals("Example", response.getBody().getName());
      server.verify();
   }

   @Test
   void unexpectedServerErrorsStillThrow() {
      var builder = UserRequestService.createRestClientBuilder("user", "password");
      var server = MockRestServiceServer.bindTo(builder).build();
      var service = new UserRequestService("https://example.test/eating", builder.build());
      server.expect(requestTo("https://example.test/eating/123"))
            .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));
      assertThrows(HttpServerErrorException.class, () -> service.requestUser("123"));
      server.verify();
   }
}
