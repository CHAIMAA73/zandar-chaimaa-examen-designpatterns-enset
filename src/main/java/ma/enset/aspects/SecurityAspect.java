package ma.enset.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.DeclarePrecedence;
import org.aspectj.lang.reflect.MethodSignature;

import java.util.Arrays;

@Aspect
// LogAspect enveloppe SecurityAspect : un appel refusé est aussi journalisé (issue : exception)
@DeclarePrecedence("ma.enset.aspects.LogAspect, ma.enset.aspects.SecurityAspect")
public class SecurityAspect {

    @Around("execution(* *(..)) && @annotation(ma.enset.aspects.SecuredBy)")
    public Object controlerAcces(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        SecuredBy securedBy = signature.getMethod().getAnnotation(SecuredBy.class);
        String methode = signature.toShortString();

        if (SecurityContext.getUtilisateurCourant() == null) {
            throw new SecurityException("Accès refusé à " + methode + " : aucun utilisateur authentifié");
        }
        for (String role : securedBy.roles()) {
            if (SecurityContext.aLeRole(role)) {
                // Rôle autorisé : la méthode s'exécute
                return joinPoint.proceed();
            }
        }
        // proceed() n'est jamais appelé : la méthode ne s'exécute pas, donc aucun changement d'état
        throw new SecurityException("Accès refusé à " + methode + " pour " + SecurityContext.getUtilisateurCourant()
                + " : rôle requis " + Arrays.toString(securedBy.roles()));
    }
}