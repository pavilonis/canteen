package lt.pavilonis.canteen;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

public class CustomResponseErrorHandler {

   static boolean isExpected(HttpStatusCode statusCode) {
      return (statusCode == HttpStatus.ACCEPTED
            || statusCode == HttpStatus.ALREADY_REPORTED
            || statusCode == HttpStatus.FORBIDDEN
            || statusCode == HttpStatus.BAD_REQUEST
            || statusCode == HttpStatus.NOT_FOUND
            || statusCode == HttpStatus.INTERNAL_SERVER_ERROR
            || statusCode == HttpStatus.MULTIPLE_CHOICES);
   }
}
