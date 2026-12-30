package mlscript.generated;
@SuppressWarnings({"unchecked", "rawtypes"})
public final class DecentModule {
  private DecentModule() {}
  public static class Decent {
    static { DecentModule.$init(); }
    private hkmc2.syntax.descent.Context context;
    private scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> rest;
    public Decent(hkmc2.syntax.descent.Context context$1) {
      this.context = context$1;
      this.rest = ((scala.collection.immutable.List) (scala.collection.immutable.Nil$.MODULE$));
    }
    private scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc> take() {
      scala.Tuple2 head$2 = null;
      head$2 = this.rest.head();
      this.rest = ((scala.collection.immutable.List) (this.rest.tail()));
      return head$2;
    }
    private Boolean boundary() {
      Boolean scrut$3 = null;
      hkmc2.syntax.Stroken scrut$4 = null;
      scrut$3 = this.rest.isEmpty();
      Object match$5 = scrut$3;
      if (MlsRuntime.same(match$5, true)) {
        return true;
      }
      else {
        scrut$4 = this.rest.head()._1();
        Object match$6 = scrut$4;
        if (match$6 instanceof hkmc2.syntax.NEWLINE$) {
          return true;
        }
        else if (match$6 instanceof hkmc2.syntax.COMMA$) {
          return true;
        }
        else {
          return false;
        }
      }
    }
    private Boolean unwrapSiblings() {
      scala.collection.immutable.List inner$7 = null;
      Boolean scrut$8 = null;
      Object tmp$9 = null;
      inner$7 = this.context.indented(this.rest.head()._1());
      scrut$8 = inner$7.isEmpty();
      Object match$10 = scrut$8;
      if (MlsRuntime.same(match$10, true)) {
        return false;
      }
      else {
        tmp$9 = ((scala.collection.SeqOps) (inner$7)).appendedAll(((scala.collection.IterableOnce) (this.rest.tail())));
        this.rest = ((scala.collection.immutable.List) (tmp$9));
        return true;
      }
    }
    private scala.collection.immutable.List<hkmc2.syntax.Tree> items(scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$11, hkmc2.syntax.descent.Kind grammar$12, Boolean continuations$13, Boolean grouped$14, Integer armPower$15) {
      scala.collection.immutable.List saved$16 = null;
      hkmc2.syntax.descent.Items trees$17 = null;
      saved$16 = this.rest;
      this.rest = input$11;
      trees$17 = this.context.items();
      lbl$18: while (true) {
        Boolean scrut$19 = null;
        Boolean scrut$20 = null;
        scala.Tuple2 sep$21 = null;
        hkmc2.syntax.Stroken scrut$22 = null;
        Boolean scrut$23 = null;
        Boolean scrut$24 = null;
        hkmc2.syntax.Tree tmp$25 = null;
        hkmc2.syntax.Tree tmp$26 = null;
        Boolean tmp$27 = null;
        scrut$19 = this.rest.isEmpty();
        Object match$28 = scrut$19;
        if (MlsRuntime.same(match$28, false)) {
          scrut$20 = this.boundary();
          Object match$29 = scrut$20;
          if (MlsRuntime.same(match$29, true)) {
            sep$21 = this.take();
            scrut$22 = ((hkmc2.syntax.Stroken) (sep$21._1()));
            Object match$30 = scrut$22;
            if (match$30 instanceof hkmc2.syntax.COMMA$) {
              scrut$23 = this.rest.isEmpty();
              Object match$31 = scrut$23;
              if (MlsRuntime.same(match$31, false)) {
                MlsRuntime.discard(this.unwrapSiblings());
                continue lbl$18;
              }
              else {
                continue lbl$18;
              }
            }
            else {
              continue lbl$18;
            }
          }
          else {
            Object match$32 = continuations$13;
            if (MlsRuntime.same(match$32, true)) {
              tmp$25 = this.arm(armPower$15);
              trees$17.add(tmp$25);
            }
            else {
              tmp$26 = this.parse(grammar$12, 0);
              trees$17.add(tmp$26);
            }
            scrut$24 = this.boundary();
            Object match$33 = scrut$24;
            if (MlsRuntime.same(match$33, false)) {
              Object match$34 = grouped$14;
              if (MlsRuntime.same(match$34, true)) {
                tmp$27 = this.unwrapSiblings();
                Object match$35 = tmp$27;
                if (MlsRuntime.same(match$35, false)) {
                  this.context.separated(this.rest);
                  lbl$36: while (true) {
                    Boolean scrut$37 = null;
                    scrut$37 = this.boundary();
                    Object match$38 = scrut$37;
                    if (MlsRuntime.same(match$38, false)) {
                      MlsRuntime.discard(this.take());
                      continue lbl$36;
                    }
                    else {
                    }
                    break;
                  }
                  continue lbl$18;
                }
                else {
                  continue lbl$18;
                }
              }
              else {
                this.context.separated(this.rest);
                lbl$39: while (true) {
                  Boolean scrut$40 = null;
                  scrut$40 = this.boundary();
                  Object match$41 = scrut$40;
                  if (MlsRuntime.same(match$41, false)) {
                    MlsRuntime.discard(this.take());
                    continue lbl$39;
                  }
                  else {
                  }
                  break;
                }
                continue lbl$18;
              }
            }
            else {
              continue lbl$18;
            }
          }
        }
        else {
        }
        break;
      }
      this.rest = saved$16;
      return trees$17.result();
    }
    private hkmc2.syntax.Tree arm(Integer power$42) {
      Boolean scrut$43 = null;
      Boolean scrut$44 = null;
      hkmc2.syntax.Tree point$45 = null;
      Boolean scrut$46 = null;
      hkmc2.syntax.Tree err$47 = null;
      scala.Option tmp$48 = null;
      scala.Option tmp$49 = null;
      scala.Tuple2 tmp$50 = null;
      scala.Tuple2 tmp$51 = null;
      tmp$48 = GrammarModule.Grammar.interlude.start(this.rest.head()._1());
      scrut$43 = tmp$48.isDefined();
      Object match$52 = scrut$43;
      if (MlsRuntime.same(match$52, true)) {
        return this.parse(GrammarModule.Grammar.interlude, 0);
      }
      else {
        tmp$49 = GrammarModule.Grammar.bare.next(this.rest.head()._1());
        scrut$44 = tmp$49.isEmpty();
        Object match$53 = scrut$44;
        if (MlsRuntime.same(match$53, true)) {
          tmp$50 = this.take();
          return this.context.expectedArm(tmp$50);
        }
        else {
          point$45 = this.context.point();
          scrut$46 = this.extendsAt(point$45, this.rest, GrammarModule.Grammar.branch, power$42);
          Object match$54 = scrut$46;
          if (MlsRuntime.same(match$54, true)) {
            return this.climb(point$45, GrammarModule.Grammar.branch, 0);
          }
          else {
            tmp$51 = this.take();
            err$47 = this.context.weakerArm(tmp$51);
            lbl$55: while (true) {
              Boolean scrut$56 = null;
              scrut$56 = this.boundary();
              Object match$57 = scrut$56;
              if (MlsRuntime.same(match$57, false)) {
                MlsRuntime.discard(this.take());
                continue lbl$55;
              }
              else {
              }
              break;
            }
            return err$47;
          }
        }
      }
    }
    private hkmc2.syntax.Tree parse(hkmc2.syntax.descent.Kind grammar$58, Integer power$59) {
      scala.Option choice$60 = null;
      Boolean scrut$61 = null;
      hkmc2.syntax.Tree first$62 = null;
      scala.Tuple2 tmp$63 = null;
      scala.Option tmp$64 = null;
      hkmc2.syntax.descent.Kind tmp$65 = null;
      choice$60 = grammar$58.start(this.rest.head()._1());
      scrut$61 = choice$60.isEmpty();
      Object match$66 = scrut$61;
      if (MlsRuntime.same(match$66, true)) {
        tmp$63 = this.take();
        return this.context.unexpected(tmp$63);
      }
      else {
        tmp$64 = scala.Option.empty();
        first$62 = this.read(((hkmc2.syntax.descent.Production) (choice$60.get())), tmp$64);
        tmp$65 = ((hkmc2.syntax.descent.Production) (choice$60.get())).after(grammar$58);
        return this.climb(first$62, tmp$65, power$59);
      }
    }
    private hkmc2.syntax.Tree climb(hkmc2.syntax.Tree first$67, hkmc2.syntax.descent.Kind grammar$68, Integer power$69) {
      hkmc2.syntax.Tree acc$70 = null;
      Boolean more$71 = null;
      acc$70 = first$67;
      more$71 = true;
      lbl$72: while (true) {
        scala.collection.immutable.List at$73 = null;
        hkmc2.syntax.Stroken t$74 = null;
        scala.collection.immutable.List group$75 = null;
        scala.Option choice$76 = null;
        Boolean scrut$77 = null;
        Boolean scrut$78 = null;
        Boolean scrut$79 = null;
        Boolean scrut$80 = null;
        Boolean scrut$81 = null;
        scala.collection.immutable.List lines$82 = null;
        scala.collection.immutable.List arms$83 = null;
        Boolean scrut$84 = null;
        Boolean scrut$85 = null;
        Boolean scrut$86 = null;
        Object scrut$87 = null;
        scala.collection.immutable.List inner$88 = null;
        Boolean scrut$89 = null;
        Boolean scrut$90 = null;
        Boolean scrut$91 = null;
        scala.collection.immutable.List tmp$92 = null;
        Boolean tmp$93 = null;
        Boolean tmp$94 = null;
        Boolean tmp$95 = null;
        hkmc2.syntax.Tree tmp$96 = null;
        Integer tmp$97 = null;
        hkmc2.syntax.Tree tmp$98 = null;
        Object tmp$99 = null;
        scala.collection.immutable.List tmp$100 = null;
        Integer tmp$101 = null;
        scala.Some tmp$102 = null;
        hkmc2.syntax.Tree tmp$103 = null;
        Object match$104 = more$71;
        if (MlsRuntime.same(match$104, true)) {
          scrut$91 = this.rest.isEmpty();
          Object match$105 = scrut$91;
          if (MlsRuntime.same(match$105, false)) {
            at$73 = this.aligned();
            t$74 = ((hkmc2.syntax.Stroken) (((scala.Tuple2) (at$73.head()))._1()));
            group$75 = this.context.continuation(t$74, GrammarModule.Grammar.bare);
            choice$76 = grammar$68.nextAfter(acc$70, at$73);
            scrut$77 = grammar$68.follows(acc$70, ((scala.Tuple2) (at$73.head())));
            Object match$106 = scrut$77;
            if (MlsRuntime.same(match$106, false)) {
              more$71 = false;
              continue lbl$72;
            }
            else {
              scrut$78 = group$75.isEmpty();
              Object match$107 = scrut$78;
              if (MlsRuntime.same(match$107, false)) {
                scrut$79 = this.extendsAt(acc$70, group$75, grammar$68, power$69);
                Object match$108 = scrut$79;
                if (MlsRuntime.same(match$108, true)) {
                  scrut$84 = this.continues(grammar$68);
                  Object match$109 = scrut$84;
                  if (MlsRuntime.same(match$109, true)) {
                    tmp$92 = this.context.indented(t$74);
                    scrut$80 = tmp$92.isEmpty();
                    Object match$110 = scrut$80;
                    if (MlsRuntime.same(match$110, false)) {
                      tmp$93 = true;
                    }
                    else {
                      tmp$93 = false;
                    }
                    $03c3$0024x$111: {
                      Object match$112 = tmp$93;
                      if (MlsRuntime.same(match$112, true)) {
                        scrut$81 = this.context.multiple(group$75);
                        Object match$113 = scrut$81;
                        if (MlsRuntime.same(match$113, false)) {
                          tmp$99 = ((scala.collection.SeqOps) (group$75)).appendedAll(((scala.collection.IterableOnce) (at$73.tail())));
                          this.rest = ((scala.collection.immutable.List) (tmp$99));
                          break $03c3$0024x$111;
                        }
                        else {
                        }
                      }
                      this.rest = ((scala.collection.immutable.List) (at$73.tail()));
                      lines$82 = this.context.separateLines(group$75);
                      tmp$94 = MlsRuntime.same(grammar$68, GrammarModule.Grammar.branch);
                      Object match$114 = tmp$94;
                      if (MlsRuntime.same(match$114, false)) {
                        tmp$95 = MlsRuntime.same(grammar$68, GrammarModule.Grammar.testOperand);
                        Object match$115 = tmp$95;
                        if (MlsRuntime.same(match$115, true)) {
                          arms$83 = this.items(lines$82, GrammarModule.Grammar.branch, true, false, power$69);
                          tmp$96 = this.context.split(acc$70, arms$83);
                          acc$70 = tmp$96;
                        }
                        else {
                          Object match$116 = tmp$93;
                          if (MlsRuntime.same(match$116, true)) {
                            tmp$97 = power$69;
                          }
                          else {
                            tmp$97 = 0;
                          }
                          tmp$98 = this.chain(acc$70, lines$82, grammar$68, tmp$97);
                          acc$70 = tmp$98;
                        }
                      }
                      else {
                        arms$83 = this.items(lines$82, GrammarModule.Grammar.branch, true, false, power$69);
                        tmp$96 = this.context.split(acc$70, arms$83);
                        acc$70 = tmp$96;
                      }
                    }
                    continue lbl$72;
                  }
                  else {
                    more$71 = false;
                    continue lbl$72;
                  }
                }
                else {
                  more$71 = false;
                  continue lbl$72;
                }
              }
              else {
                scrut$85 = choice$76.isDefined();
                $03c3$0024x$117: {
                  Object match$118 = scrut$85;
                  if (MlsRuntime.same(match$118, true)) {
                    tmp$101 = ((hkmc2.syntax.descent.Production) (choice$76.get())).leftPower(t$74);
                    scrut$87 = (tmp$101 > power$69);
                    Object match$119 = scrut$87;
                    if (MlsRuntime.same(match$119, true)) {
                      scrut$86 = this.continues(grammar$68);
                      Object match$120 = scrut$86;
                      if (MlsRuntime.same(match$120, true)) {
                        this.rest = at$73;
                        tmp$102 = new scala.Some(acc$70);
                        tmp$103 = this.read(((hkmc2.syntax.descent.Production) (choice$76.get())), tmp$102);
                        acc$70 = tmp$103;
                        break $03c3$0024x$117;
                      }
                      else {
                      }
                    }
                    else {
                    }
                  }
                  inner$88 = this.context.indented(t$74);
                  scrut$89 = inner$88.isEmpty();
                  Object match$121 = scrut$89;
                  if (MlsRuntime.same(match$121, false)) {
                    scrut$90 = this.extendsAt(acc$70, inner$88, grammar$68, power$69);
                    Object match$122 = scrut$90;
                    if (MlsRuntime.same(match$122, true)) {
                      tmp$100 = this.context.join(inner$88, grammar$68, ((scala.collection.immutable.List) (at$73.tail())));
                      this.rest = tmp$100;
                    }
                    else {
                      more$71 = false;
                    }
                  }
                  else {
                    more$71 = false;
                  }
                }
                continue lbl$72;
              }
            }
          }
          else {
          }
        }
        else {
        }
        break;
      }
      return acc$70;
    }
    private hkmc2.syntax.Tree chain(hkmc2.syntax.Tree first$123, scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> lines$124, hkmc2.syntax.descent.Kind grammar$125, Integer power$126) {
      scala.collection.immutable.List saved$127 = null;
      hkmc2.syntax.Tree acc$128 = null;
      Boolean more$129 = null;
      Object tmp$130 = null;
      saved$127 = this.rest;
      this.rest = lines$124;
      acc$128 = first$123;
      more$129 = true;
      lbl$131: while (true) {
        Boolean scrut$132 = null;
        scala.Tuple2 at$133 = null;
        scala.Option choice$134 = null;
        Boolean scrut$135 = null;
        Boolean scrut$136 = null;
        Object scrut$137 = null;
        hkmc2.syntax.Tree next$138 = null;
        Boolean scrut$139 = null;
        Boolean scrut$140 = null;
        Boolean tmp$141 = null;
        Boolean tmp$142 = null;
        scala.Option tmp$143 = null;
        scala.Tuple2 tmp$144 = null;
        scala.Tuple2 tmp$145 = null;
        Integer tmp$146 = null;
        scala.Some tmp$147 = null;
        hkmc2.syntax.Tree tmp$148 = null;
        scala.Tuple2 tmp$149 = null;
        Object match$150 = more$129;
        if (MlsRuntime.same(match$150, true)) {
          scrut$140 = this.rest.isEmpty();
          Object match$151 = scrut$140;
          if (MlsRuntime.same(match$151, false)) {
            scrut$132 = this.boundary();
            Object match$152 = scrut$132;
            if (MlsRuntime.same(match$152, true)) {
              MlsRuntime.discard(this.take());
              continue lbl$131;
            }
            else {
              at$133 = this.rest.head();
              choice$134 = grammar$125.nextAfter(acc$128, this.rest);
              Object match$153 = choice$134.isEmpty();
              if (MlsRuntime.same(match$153, false)) {
                scrut$135 = grammar$125.follows(acc$128, at$133);
                Object match$154 = scrut$135;
                if (MlsRuntime.same(match$154, false)) {
                  tmp$142 = true;
                }
                else {
                  tmp$142 = false;
                }
                tmp$141 = tmp$142;
              }
              else {
                tmp$141 = true;
              }
              Object match$155 = tmp$141;
              if (MlsRuntime.same(match$155, true)) {
                tmp$143 = GrammarModule.Grammar.branch.next(((hkmc2.syntax.Stroken) (at$133._1())));
                scrut$136 = tmp$143.isDefined();
                Object match$156 = scrut$136;
                if (MlsRuntime.same(match$156, true)) {
                  tmp$144 = this.take();
                  this.context.weakerArm(tmp$144);
                }
                else {
                  tmp$145 = this.take();
                  this.context.expectedArm(tmp$145);
                }
                lbl$157: while (true) {
                  Boolean scrut$158 = null;
                  scrut$158 = this.boundary();
                  Object match$159 = scrut$158;
                  if (MlsRuntime.same(match$159, false)) {
                    MlsRuntime.discard(this.take());
                    continue lbl$157;
                  }
                  else {
                  }
                  break;
                }
                continue lbl$131;
              }
              else {
                tmp$146 = ((hkmc2.syntax.descent.Production) (choice$134.get())).leftPower(((hkmc2.syntax.Stroken) (at$133._1())));
                scrut$137 = (tmp$146 > power$126);
                Object match$160 = scrut$137;
                if (MlsRuntime.same(match$160, true)) {
                  tmp$147 = new scala.Some(acc$128);
                  next$138 = this.read(((hkmc2.syntax.descent.Production) (choice$134.get())), tmp$147);
                  tmp$148 = this.climb(next$138, grammar$125, power$126);
                  acc$128 = tmp$148;
                  continue lbl$131;
                }
                else {
                  scrut$139 = this.context.multiple(this.rest);
                  Object match$161 = scrut$139;
                  if (MlsRuntime.same(match$161, true)) {
                    tmp$149 = this.take();
                    this.context.weakerArm(tmp$149);
                    lbl$162: while (true) {
                      Boolean scrut$163 = null;
                      scrut$163 = this.boundary();
                      Object match$164 = scrut$163;
                      if (MlsRuntime.same(match$164, false)) {
                        MlsRuntime.discard(this.take());
                        continue lbl$162;
                      }
                      else {
                      }
                      break;
                    }
                    continue lbl$131;
                  }
                  else {
                    more$129 = false;
                    continue lbl$131;
                  }
                }
              }
            }
          }
          else {
          }
        }
        else {
        }
        break;
      }
      tmp$130 = ((scala.collection.SeqOps) (this.rest)).appendedAll(saved$127);
      this.rest = ((scala.collection.immutable.List) (tmp$130));
      return acc$128;
    }
    private scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> aligned() {
      Boolean scrut$165 = null;
      hkmc2.syntax.Stroken scrut$166 = null;
      scrut$165 = this.rest.isEmpty();
      Object match$167 = scrut$165;
      if (MlsRuntime.same(match$167, false)) {
        scrut$166 = this.rest.head()._1();
        Object match$168 = scrut$166;
        if (match$168 instanceof hkmc2.syntax.NEWLINE$) {
          return ((scala.collection.immutable.List) (this.rest.tail()));
        }
        else {
          return this.rest;
        }
      }
      else {
        return this.rest;
      }
    }
    private Boolean continues(hkmc2.syntax.descent.Kind grammar$169) {
      hkmc2.syntax.Stroken scrut$170 = null;
      hkmc2.syntax.Stroken t$171 = null;
      scala.Option tmp$172 = null;
      scala.Option tmp$173 = null;
      scrut$170 = this.rest.head()._1();
      Object match$174 = scrut$170;
      if (match$174 instanceof hkmc2.syntax.NEWLINE$) {
        t$171 = ((hkmc2.syntax.Stroken) (((scala.Tuple2) (((scala.collection.immutable.List) (this.rest.tail())).head()))._1()));
        tmp$172 = grammar$169.start(t$171);
        Object match$175 = tmp$172.isEmpty();
        if (MlsRuntime.same(match$175, true)) {
          tmp$173 = GrammarModule.Grammar.statement.start(t$171);
          return tmp$173.isEmpty();
        }
        else {
          return false;
        }
      }
      else {
        return true;
      }
    }
    private Boolean extendsAt(hkmc2.syntax.Tree acc$176, scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> tokens$177, hkmc2.syntax.descent.Kind grammar$178, Integer power$179) {
      hkmc2.syntax.Stroken t$180 = null;
      scala.Option choice$181 = null;
      Boolean scrut$182 = null;
      Integer tmp$183 = null;
      t$180 = tokens$177.head()._1();
      choice$181 = grammar$178.nextAfter(acc$176, tokens$177);
      scrut$182 = choice$181.isDefined();
      Object match$184 = scrut$182;
      if (MlsRuntime.same(match$184, true)) {
        tmp$183 = ((hkmc2.syntax.descent.Production) (choice$181.get())).leftPower(t$180);
        return (tmp$183 > power$179);
      }
      else {
        return false;
      }
    }
    private hkmc2.syntax.Tree read(hkmc2.syntax.descent.Production rule$185, scala.Option<hkmc2.syntax.Tree> lhs$186) {
      scala.Tuple2 head$187 = null;
      Boolean scrut$188 = null;
      hkmc2.syntax.descent.Parts parts$189 = null;
      Object i$190 = null;
      scala.collection.immutable.List tmp$191 = null;
      scala.collection.immutable.List tmp$192 = null;
      head$187 = this.take();
      scrut$188 = rule$185.inside().isDefined();
      Object match$193 = scrut$188;
      if (MlsRuntime.same(match$193, true)) {
        tmp$191 = this.context.contents(((hkmc2.syntax.Stroken) (head$187._1())));
        tmp$192 = this.items(tmp$191, rule$185.inside().get(), false, true, 0);
      }
      else {
        tmp$192 = ((scala.collection.immutable.List) (scala.collection.immutable.Nil$.MODULE$));
      }
      parts$189 = new hkmc2.syntax.descent.Parts(head$187, lhs$186, tmp$192, rule$185.size());
      i$190 = 0;
      lbl$194: while (true) {
        Object scrut$195 = null;
        hkmc2.syntax.descent.Step step$196 = null;
        Integer p$197 = null;
        Boolean scrut$198 = null;
        Boolean scrut$199 = null;
        Boolean tmp$200 = null;
        hkmc2.syntax.Tree tmp$201 = null;
        Object tmp$202 = null;
        scrut$195 = (((Number) (i$190)).doubleValue() < rule$185.size());
        Object match$203 = scrut$195;
        if (MlsRuntime.same(match$203, true)) {
          step$196 = rule$185.step(((Integer) (i$190)));
          p$197 = rule$185.rightPower(((hkmc2.syntax.Stroken) (head$187._1())), step$196);
          scrut$198 = step$196.marker().isDefined();
          Object match$204 = scrut$198;
          if (MlsRuntime.same(match$204, true)) {
            MlsRuntime.discard(this.clause(step$196, head$187, p$197, parts$189, ((Integer) (i$190))));
          }
          else {
            scrut$199 = step$196.optional();
            Object match$205 = scrut$199;
            if (MlsRuntime.same(match$205, false)) {
              tmp$201 = this.operand(step$196.kind(), p$197, head$187);
              parts$189.put(((Integer) (i$190)), head$187, tmp$201);
            }
            else {
              tmp$200 = this.canStart(step$196.kind());
              Object match$206 = tmp$200;
              if (MlsRuntime.same(match$206, true)) {
                tmp$201 = this.operand(step$196.kind(), p$197, head$187);
                parts$189.put(((Integer) (i$190)), head$187, tmp$201);
              }
              else {
              }
            }
          }
          tmp$202 = MlsRuntime.add(i$190, 1);
          i$190 = tmp$202;
          continue lbl$194;
        }
        else {
        }
        break;
      }
      return this.context.finish(rule$185, parts$189);
    }
    private Boolean canStart(hkmc2.syntax.descent.Kind grammar$207) {
      Boolean scrut$208 = null;
      scala.Option tmp$209 = null;
      scrut$208 = this.boundary();
      Object match$210 = scrut$208;
      if (MlsRuntime.same(match$210, true)) {
        return false;
      }
      else {
        tmp$209 = grammar$207.start(this.rest.head()._1());
        return tmp$209.isDefined();
      }
    }
    private hkmc2.syntax.Tree operand(hkmc2.syntax.descent.Kind grammar$211, Integer power$212, scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc> after$213) {
      Boolean scrut$214 = null;
      Boolean scrut$215 = null;
      hkmc2.syntax.Stroken scrut$216 = null;
      Boolean scrut$217 = null;
      scala.Option tmp$218 = null;
      scrut$214 = this.rest.isEmpty();
      Object match$219 = scrut$214;
      if (MlsRuntime.same(match$219, false)) {
        scrut$216 = this.rest.head()._1();
        Object match$220 = scrut$216;
        if (match$220 instanceof hkmc2.syntax.NEWLINE$) {
          tmp$218 = grammar$211.start(((hkmc2.syntax.Stroken) (((scala.Tuple2) (((scala.collection.immutable.List) (this.rest.tail())).head()))._1())));
          scrut$215 = tmp$218.isDefined();
          Object match$221 = scrut$215;
          if (MlsRuntime.same(match$221, true)) {
            MlsRuntime.discard(this.take());
          }
          else {
          }
        }
        else {
        }
      }
      scrut$217 = this.boundary();
      Object match$222 = scrut$217;
      if (MlsRuntime.same(match$222, true)) {
        return this.context.expected(grammar$211.name(), this.rest, after$213);
      }
      else {
        return this.parse(grammar$211, power$212);
      }
    }
    private MlsRuntime.Unit clause(hkmc2.syntax.descent.Step step$223, scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc> head$224, Integer power$225, hkmc2.syntax.descent.Parts parts$226, Integer i$227) {
      scala.collection.immutable.List at$228 = null;
      Boolean scrut$229 = null;
      scala.Tuple2 marker$230 = null;
      Boolean scrut$231 = null;
      Boolean scrut$232 = null;
      hkmc2.syntax.Tree tmp$233 = null;
      hkmc2.syntax.Tree tmp$234 = null;
      at$228 = this.aligned();
      scrut$229 = at$228.isEmpty();
      $03c3$0024x$235: {
        Object match$236 = scrut$229;
        if (MlsRuntime.same(match$236, false)) {
          scrut$231 = step$223.accepts(((hkmc2.syntax.Stroken) (((scala.Tuple2) (at$228.head()))._1())));
          Object match$237 = scrut$231;
          if (MlsRuntime.same(match$237, true)) {
            this.rest = at$228;
            marker$230 = this.take();
            tmp$234 = this.operand(step$223.kind(), power$225, marker$230);
            parts$226.put(i$227, marker$230, tmp$234);
            break $03c3$0024x$235;
          }
          else {
          }
        }
        scrut$232 = step$223.optional();
        Object match$238 = scrut$232;
        if (MlsRuntime.same(match$238, false)) {
          tmp$233 = this.context.missingClause(step$223.marker().get(), at$228, parts$226);
          parts$226.put(i$227, head$224, tmp$233);
        }
        else {
        }
      }
      return MlsRuntime.Unit.INSTANCE;
    }
    public scala.collection.immutable.List<hkmc2.syntax.Tree> program(scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$239) {
      return this.items(input$239, GrammarModule.Grammar.statement, false, false, 0);
    }
  }
  public static void $init() {}
  public static final Object $result = $entry();
  private static Object $entry() {
    GrammarModule.$init();
    Object Decent$240 = null;
    return MlsRuntime.Unit.INSTANCE;
  }
}
