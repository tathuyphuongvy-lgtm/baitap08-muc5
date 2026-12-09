package vn.edu.hcmute.catalog;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindException;

@Component
class GraphqlErrors extends DataFetcherExceptionResolverAdapter {
    @Override
    protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {
        if (ex instanceof CatalogException error) {
            ErrorType type = error.status() == HttpStatus.NOT_FOUND ? ErrorType.NOT_FOUND : ErrorType.BAD_REQUEST;
            return GraphqlErrorBuilder.newError(env).errorType(type).message(error.getMessage()).build();
        }
        if (ex instanceof DataIntegrityViolationException) {
            return GraphqlErrorBuilder.newError(env).errorType(ErrorType.BAD_REQUEST)
                    .message("Tên đã tồn tại hoặc dữ liệu đang được bản ghi khác sử dụng.").build();
        }
        if (ex instanceof OptimisticLockingFailureException) {
            return GraphqlErrorBuilder.newError(env).errorType(ErrorType.BAD_REQUEST)
                    .message("Dữ liệu vừa thay đổi. Hãy tải lại danh sách.").build();
        }
        if (ex instanceof BindException) {
            return GraphqlErrorBuilder.newError(env).errorType(ErrorType.BAD_REQUEST)
                    .message("Dữ liệu gửi lên sai định dạng. Hãy kiểm tra ID và các trường nhập.").build();
        }
        return null;
    }
}
