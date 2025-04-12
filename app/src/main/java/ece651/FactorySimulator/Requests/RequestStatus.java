package ece651.FactorySimulator.Requests;

/**
 * Enumerate Class for request status.
 *
 * <ul>
 *   <li>PENDING: request is successfully initialized</li>
 *   <li>WAITING: new sub-request is sent to downstream Factory, waiting for resources</li>
 *   <li>READY: All resources for this Request is ready</li>
 *   <li>WORKING: current Factory is processing this Request</li>
 * </ul>
 */
public enum RequestStatus {
    PENDING, // Request is successfully initialized
    WAITING, // Request is waiting for resources
    READY, // Needed resources are ENOUGH but not yet processed
    WORKING, // Request is being processed
    COMPLETED, // Process is completed
    DELIVERED // Resource is delivered to the destination
}
