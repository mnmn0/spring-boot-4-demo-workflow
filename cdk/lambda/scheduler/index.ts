import { ECSClient, UpdateServiceCommand } from "@aws-sdk/client-ecs";

const client = new ECSClient({});

interface SchedulerEvent {
  desiredCount: number;
}

export const handler = async (event: SchedulerEvent): Promise<void> => {
  const desiredCount = Number(event?.desiredCount);
  if (!Number.isInteger(desiredCount) || desiredCount < 0) {
    throw new Error(`Invalid desiredCount: ${JSON.stringify(event)}`);
  }

  await client.send(
    new UpdateServiceCommand({
      cluster: process.env.CLUSTER_ARN,
      service: process.env.SERVICE_ARN,
      desiredCount,
    }),
  );

  console.log(`Updated service desiredCount to ${desiredCount}`);
};
