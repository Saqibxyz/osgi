package com.client;

import definition.SortArray;
import org.osgi.framework.*;

import java.util.ArrayList;
import java.util.List;

public class Client implements BundleActivator, ServiceListener {
    private BundleContext ctx;
    private ServiceReference<SortArray> serviceReference;

    @Override
    public void start(BundleContext ctx) {
        this.ctx = ctx;
        try {
            ctx.addServiceListener(this, "(objectClass=" + SortArray.class.getName() + ")");
            System.out.println("Client started and listening for SortArray services...");
        } catch (InvalidSyntaxException e) {
            System.err.println("Invalid filter syntax: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void serviceChanged(ServiceEvent serviceEvent) {
        switch (serviceEvent.getType()) {
            case ServiceEvent.REGISTERED:
                System.out.println("Service registered.");
                serviceReference = (ServiceReference<SortArray>) serviceEvent.getServiceReference();
                SortArray sortArray = ctx.getService(serviceReference);

                List<Integer> input = new ArrayList<>(List.of(1, 2, 3, 4, 5, 2, 1, 5, 4, 7));
                List<? extends Number> sorted = sortArray.sort(input);
                System.out.println("Sorted array: " + sorted);
                break;

            case ServiceEvent.UNREGISTERING:
                System.out.println("Service unregistered.");
                ctx.ungetService(serviceEvent.getServiceReference());
                break;

            default:
                break;
        }
    }

    @Override
    public void stop(BundleContext bundleContext) {
        System.out.println("Client bundle stopped.");
        if (serviceReference != null) {
            ctx.ungetService(serviceReference);
        }
    }
}
