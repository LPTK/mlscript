import client from "../mlscript-compile/ShortCircuitImport.mjs"

// Each call passes this module's default export as an eager argument before its initialization.
export default [() => client.conjunction(false), () => client.disjunction(true)].map(read => {
  try {
    read()
    return false
  } catch (error) {
    if (error instanceof ReferenceError) return true
    throw error
  }
})
