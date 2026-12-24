package si.skupina7.api;


import io.quarkus.oidc.IdToken;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.jwt.JsonWebToken;

/*
The browser keeps the session cookie, Quarkus turns it back into the Google ID token for every
request.
We need this class to contain the token here everything else recives the plain
string id()

This class reads the claims for this token.
Claims: JSON web token claims are pieces of information asserted about a subject.

Request scope - it creates one user per HTTP request
 */
@RequestScoped
public class CurrentUser {

    @Inject
    SecurityIdentity identity;

    @Inject
    @IdToken
    JsonWebToken idToken;

    /*
    check if the user is authenticated
    if .isAnonymous() returns true when nobody is signed in
     */
    public boolean isAuthenticated(){
        return !identity.isAnonymous();
    }

    /*
    returns a unique identifier, Google's 'sub' (subject) - which is unique and never changes for an account
     */
    public String id(){
        return idToken.getSubject();
    }

    public String email() {
        return idToken.getClaim("email");
    }

    public String name() {
        return idToken.getClaim("name");
    }

}
