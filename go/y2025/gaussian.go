package main

import "math/big"

// Matrix is a grid of exact rational numbers -- rows are equations,
// the last column is the right-hand side (the augmented column).
type Matrix [][]*big.Rat

func rat(n int64) *big.Rat {
	return big.NewRat(n, 1)
}

// toRREF reduces m to Reduced Row Echelon Form in place.
// It returns, in row order, which column ended up as that row's pivot.
// A column that never becomes a pivot is a free variable.
func (m Matrix) toRREF() (pivotCols []int) {
	rows := len(m)
	if rows == 0 {
		return nil
	}
	cols := len(m[0])

	pivotRow := 0
	for col := 0; col < cols && pivotRow < rows; col++ {
		sel := -1
		for r := pivotRow; r < rows; r++ {
			if m[r][col].Sign() != 0 {
				sel = r
				break
			}
		}
		if sel == -1 {
			continue // no pivot available in this column -> free variable
		}

		m[pivotRow], m[sel] = m[sel], m[pivotRow]

		pivotVal := new(big.Rat).Set(m[pivotRow][col])
		for c := 0; c < cols; c++ {
			m[pivotRow][c].Quo(m[pivotRow][c], pivotVal)
		}

		for r := 0; r < rows; r++ {
			if r == pivotRow {
				continue
			}
			factor := new(big.Rat).Set(m[r][col])
			if factor.Sign() == 0 {
				continue
			}
			for c := 0; c < cols; c++ {
				term := new(big.Rat).Mul(factor, m[pivotRow][c])
				m[r][c].Sub(m[r][c], term)
			}
		}

		pivotCols = append(pivotCols, col)
		pivotRow++
	}

	return pivotCols
}

// freeColumns returns every column index (excluding the rhs column) that
// never became a pivot -- the free variables left undetermined by the
// equations alone.
func (m Matrix) freeColumns(pivotCols []int) []int {
	numColumns := len(m[0]) - 1 // exclude the rhs column

	isPivot := make([]bool, numColumns)
	for _, c := range pivotCols {
		isPivot[c] = true
	}

	var free []int
	for c := 0; c < numColumns; c++ {
		if !isPivot[c] {
			free = append(free, c)
		}
	}
	return free
}

func gcd(a, b int64) int64 {
	for b != 0 {
		a, b = b, a%b
	}
	if a < 0 {
		return -a
	}
	return a
}

func lcm(a, b int64) int64 {
	return a / gcd(a, b) * b
}

// scaledInt returns r * scale as a plain int64. scale must be an exact
// multiple of r's denominator, so the result is always an exact integer --
// no rounding involved.
func scaledInt(r *big.Rat, scale int64) int64 {
	n := new(big.Int).Mul(r.Num(), big.NewInt(scale))
	n.Quo(n, r.Denom())
	return n.Int64()
}

// pivotRow is one RREF row, rescaled so every entry is a plain integer:
// the original row divided by denom equals this row divided by denom too,
// just cleared of fractions so evaluating it during the search is cheap
// int64 arithmetic instead of exact-fraction allocation.
type pivotRow struct {
	pivotCol    int
	denom       int64
	rhsScaled   int64
	coeffScaled []int64 // aligned with freeCols
}

// pivotRows is a rescaled RREF, ready for cheap repeated evaluation.
type pivotRows []pivotRow

func (m Matrix) preparePivotRows(pivotCols []int, freeCols []int) pivotRows {
	rhsCol := len(m[0]) - 1
	rows := make(pivotRows, len(pivotCols))

	for i, pc := range pivotCols {
		row := m[i]

		denom := int64(1)
		denom = lcm(denom, row[rhsCol].Denom().Int64())
		for _, fc := range freeCols {
			denom = lcm(denom, row[fc].Denom().Int64())
		}

		coeffScaled := make([]int64, len(freeCols))
		for j, fc := range freeCols {
			coeffScaled[j] = scaledInt(row[fc], denom)
		}

		rows[i] = pivotRow{
			pivotCol:    pc,
			denom:       denom,
			rhsScaled:   scaledInt(row[rhsCol], denom),
			coeffScaled: coeffScaled,
		}
	}

	return rows
}

// evaluate plugs a specific assignment of the free variables into the
// rescaled pivot rows and reports the resulting total presses. ok is false
// if any pivot variable comes out negative or non-integer, meaning this
// assignment isn't a valid solution.
func (rows pivotRows) evaluate(assignment []int) (total int, ok bool) {
	for _, row := range rows {
		scaled := row.rhsScaled
		for j, coeff := range row.coeffScaled {
			if assignment[j] != 0 {
				scaled -= coeff * int64(assignment[j])
			}
		}

		if scaled%row.denom != 0 {
			return 0, false
		}
		v := scaled / row.denom
		if v < 0 {
			return 0, false
		}
		total += int(v)
	}

	for _, v := range assignment {
		total += v
	}

	return total, true
}
