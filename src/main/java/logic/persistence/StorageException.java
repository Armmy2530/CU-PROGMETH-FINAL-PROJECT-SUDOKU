/*
 * Checked exception raised for persistence and puzzle import/export failures.
 */
package logic.persistence;

/**
 * Indicates an I/O or format error while saving, loading, importing, or exporting data.
 */
public class StorageException extends Exception {

    /**
     * Creates a storage exception with a descriptive error message.
     *
     * @param message detail message
     */
    public StorageException(String message) {
        super(message);
    }

    /**
     * Creates a storage exception with a detail message and underlying cause.
     *
     * @param message detail message
     * @param cause   root exception cause
     */
    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
