
package app.routes;

import app.controllers.UserDetailsController;
import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.*;

public class UserDetailsRoute {

    private final UserDetailsController controller =
            new UserDetailsController();

    public EndpointGroup getRoutes() {

        return () -> {
            get("/me", controller::read);
            put("/me", controller::update);
        };
    }
}
