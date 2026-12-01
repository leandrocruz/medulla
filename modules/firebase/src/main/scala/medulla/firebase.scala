package medulla

object firebase {

  import neotype.*
  import com.raquo.airstream.core.EventStream
  import scala.scalajs.js.annotation.*
  import scala.scalajs.js
  import scala.concurrent.{ExecutionContext, Future}

  type JWToken = JWToken.Type
  object JWToken extends Newtype[String]

  trait FirebaseConfig {
    def name    : String
    def options : FirebaseOptions
  }

  trait FirebaseEngine {
    def login   (fn: Auth => Future[UserCredential])(using ExecutionContext): Future[JWToken]
    def register(fn: Auth => Future[UserCredential])(using ExecutionContext): Future[JWToken]
  }

  case class InMemoryFirebaseEngine(config: FirebaseConfig) extends FirebaseEngine {
    private val app  = Firebase.initializeApp(config.options, config.name)
    private val auth = FirebaseAuth.getAuth(app)
    auth.setPersistence(FirebaseAuth.inMemoryPersistence)

    private def runAuth(fn: Auth => Future[UserCredential])(using ExecutionContext) = {
      for
        uc    <- fn(auth)
        token <- uc.user.getIdToken(true).toFuture
      yield JWToken.unsafeMake(token)
    }

    def login   (fn: Auth => Future[UserCredential])(using ExecutionContext) = runAuth(fn)
    def register(fn: Auth => Future[UserCredential])(using ExecutionContext) = runAuth(fn)
  }

  /**
   * https://firebase.google.com/docs/reference/js/app.firebaseoptions.md#firebaseoptions_interface
   */
  trait FirebaseOptions extends js.Object {
    val appId             : js.UndefOr[String] = js.undefined
    val apiKey            : js.UndefOr[String] = js.undefined
    val authDomain        : js.UndefOr[String] = js.undefined
    val projectId         : js.UndefOr[String] = js.undefined
    val storageBucket     : js.UndefOr[String] = js.undefined
    val messagingSenderId : js.UndefOr[String] = js.undefined
  }

  @js.native
  trait Persistence extends js.Object {
    @JSName("type")
    val kind: String = js.native
  }

  /**
   * https://firebase.google.com/docs/reference/js/auth.auth.md#auth_interface
   */
  @js.native
  trait Auth extends js.Object {
    val app  : FirebaseApp = js.native
    val name : String      = js.native
    def setPersistence(persistence: Persistence): js.Promise[Unit]
  }

  /**
   * https://firebase.google.com/docs/reference/js/app.firebaseapp.md#firebaseapp_interface
   */
  @js.native
  trait FirebaseApp extends js.Object {
    val name    : String          = js.native
    val options : FirebaseOptions = js.native
  }

  @js.native
  trait AuthProvider extends js.Object

  @js.native
  @JSImport("firebase/auth", "SAMLAuthProvider")
  class SAMLAuthProvider(val providerId: String = js.native) extends AuthProvider

  @js.native
  @JSImport("firebase/auth", "GoogleAuthProvider")
  class GoogleAuthProvider() extends AuthProvider {
    def addScope(scope: String): GoogleAuthProvider = js.native
  }

  @js.native
  @JSImport("firebase/auth", "GithubAuthProvider")
  class GithubAuthProvider() extends AuthProvider {
    def addScope(scope: String): GithubAuthProvider = js.native
  }

  @js.native
  @JSImport("firebase/auth", "OAuthProvider")
  class OAuthProvider(val providerId: String = js.native) extends AuthProvider {
    def addScope            (scope: String)      : OAuthProvider = js.native
    def setCustomParameters (params: js.Object)  : OAuthProvider = js.native
  }

  trait ActionCodeSettings extends js.Object {
    val url             : String
    val handleCodeInApp : js.UndefOr[Boolean] = js.undefined
  }

  @js.native
  trait User extends js.Object {
    def getIdToken(forceRefresh: Boolean): js.Promise[String] = js.native
    def tenantId: Option[String] = js.native
  }

  @js.native
  trait UserCredential extends js.Object {
    val providerId: String = js.native
    def user: User = js.native
  }

  object Firebase {
    @js.native
    @JSImport("firebase/app", "initializeApp")
    def initializeApp(options: FirebaseOptions, name: String): FirebaseApp = js.native
  }

  /**
   * https://firebase.google.com/docs/reference/js/auth
   */
  object FirebaseAuth {

    /**
     * https://firebase.google.com/docs/reference/js/auth.md#getauth_cf608e1
     */
    @js.native
    @JSImport("firebase/auth", "getAuth")
    def getAuth(app: FirebaseApp): Auth  = js.native

    @js.native
    @JSImport("firebase/auth", "inMemoryPersistence")
    val inMemoryPersistence: Persistence = js.native

    @js.native
    @JSImport("firebase/auth", "signInWithPopup")
    def signInWithPopup(auth: Auth, provider: AuthProvider): js.Promise[UserCredential] = js.native

    @js.native
    @JSImport("firebase/auth", "signInWithEmailAndPassword")
    def signInWithEmailAndPassword(auth: Auth, email: String, password: String): js.Promise[UserCredential] = js.native

    @js.native
    @JSImport("firebase/auth", "createUserWithEmailAndPassword")
    def createUserWithEmailAndPassword(auth: Auth, email: String, password: String): js.Promise[UserCredential] = js.native

    @js.native
    @JSImport("firebase/auth", "sendSignInLinkToEmail")
    def sendSignInLinkToEmail(auth: Auth, email: String, settings: ActionCodeSettings): js.Promise[Unit] = js.native

    @js.native
    @JSImport("firebase/auth", "signInWithEmailLink")
    def signInWithEmailLink(auth: Auth, email: String, emailLink: String): js.Promise[UserCredential] = js.native

    @js.native
    @JSImport("firebase/auth", "isSignInWithEmailLink")
    def isSignInWithEmailLink(auth: Auth, emailLink: String): Boolean = js.native
  }
}
