package be.alrelys.winestoragerestclients.exception;

public class ResourceNotFoundException extends Exception {
    public ResourceNotFoundException(String wijnhuisNietGevonden) {
        super(wijnhuisNietGevonden);
    }
}
