import { Construct } from "constructs";
import * as cdk from "aws-cdk-lib";
import * as ec2 from "aws-cdk-lib/aws-ec2";
import * as rds from "aws-cdk-lib/aws-rds";
import * as secretsmanager from "aws-cdk-lib/aws-secretsmanager";

export interface DatabaseProps {
  readonly vpc: ec2.IVpc;
}

export class Database extends Construct {
  public readonly securityGroup: ec2.ISecurityGroup;
  public readonly secret: secretsmanager.ISecret;
  public readonly clusterEndpointHostname: string;

  constructor(scope: Construct, id: string, props: DatabaseProps) {
    super(scope, id);

    const securityGroup = new ec2.SecurityGroup(this, "DbSg", {
      vpc: props.vpc,
      description: "Aurora Serverless v2",
    });
    this.securityGroup = securityGroup;

    const cluster = new rds.DatabaseCluster(this, "AuroraCluster", {
      engine: rds.DatabaseClusterEngine.auroraPostgres({
        version: rds.AuroraPostgresEngineVersion.VER_16_6,
      }),
      credentials: rds.Credentials.fromGeneratedSecret("appuser"),
      defaultDatabaseName: "spring_boot_template",
      writer: rds.ClusterInstance.serverlessV2("Writer"),
      serverlessV2MinCapacity: 0,
      serverlessV2MaxCapacity: 2,
      vpc: props.vpc,
      vpcSubnets: { subnetType: ec2.SubnetType.PRIVATE_ISOLATED },
      securityGroups: [securityGroup],
      storageEncrypted: true,
      deletionProtection: false,
      removalPolicy: cdk.RemovalPolicy.DESTROY,
    });

    if (!cluster.secret) {
      throw new Error("Aurora cluster must have a generated secret");
    }
    this.secret = cluster.secret;
    this.clusterEndpointHostname = cluster.clusterEndpoint.hostname;
  }
}
