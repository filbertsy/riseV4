package client.podium;
// This class documents the patch that must be applied to PodiumClient.java:
// In onInitializeClient(), after creating eventBus, add:
//   eventBus.subscribe(new PodiumKeyHandler());
// (Already included in generated PodiumClient.java if regenerated)
