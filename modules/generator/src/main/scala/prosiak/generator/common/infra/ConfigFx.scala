package prosiak.generator.common.infra
import turbolift.effects.ReaderEffect
import prosiak.generator.Config


case object ConfigFx extends ReaderEffect[Config]

type ConfigFx = ConfigFx.type
