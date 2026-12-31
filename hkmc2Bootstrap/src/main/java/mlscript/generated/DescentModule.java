package mlscript.generated;
@SuppressWarnings({"unchecked", "rawtypes"})
public final class DescentModule {
  private DescentModule() {}
  public static Object token(scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$1) {
    Boolean scrut$2 = null;
    scrut$2 = input$1.isEmpty();
    Object match$3 = scrut$2;
    if (MlsRuntime.same(match$3, true)) {
      return null;
    }
    else {
      return input$1.head()._1();
    }
  }
  public static Boolean isBlock(Object t$4) {
    hkmc2.syntax.BRACKETS group$5 = null;
    hkmc2.syntax.BracketKind scrut$6 = null;
    Object match$7 = t$4;
    if (match$7 instanceof hkmc2.syntax.BRACKETS) {
      group$5 = ((hkmc2.syntax.BRACKETS) (t$4));
      scrut$6 = group$5.k();
      Object match$8 = scrut$6;
      if (match$8 instanceof hkmc2.syntax.BracketKind.Indent$) {
        return true;
      }
      else if (match$8 instanceof hkmc2.syntax.BracketKind.Curly$) {
        return true;
      }
      else {
        return false;
      }
    }
    else {
      return false;
    }
  }
  public static Boolean separator(Object t$9, Boolean lines$10) {
    Object match$11 = t$9;
    if (match$11 instanceof hkmc2.syntax.COMMA$) {
      return true;
    }
    else if (match$11 instanceof hkmc2.syntax.NEWLINE$) {
      return lines$10;
    }
    else {
      return false;
    }
  }
  public static Integer bindingPower(hkmc2.syntax.Keyword kw$12) {
    Boolean scrut$13 = null;
    scrut$13 = kw$12.rightPrec().isDefined();
    Object match$14 = scrut$13;
    if (MlsRuntime.same(match$14, true)) {
      return ((Integer) (kw$12.rightPrec().get()));
    }
    else {
      return 1;
    }
  }
  public static class Descent {
    static { DescentModule.$init(); }
    private hkmc2.syntax.BootstrapContext parser;
    public Descent(hkmc2.syntax.BootstrapContext parser$15) {
      this.parser = parser$15;
    }
    public hkmc2.syntax.Tree tree(scala.Option<hkmc2.syntax.Tree> result$16) {
      Boolean scrut$17 = null;
      scrut$17 = result$16.isDefined();
      Object match$18 = scrut$17;
      if (MlsRuntime.same(match$18, true)) {
        return result$16.get();
      }
      else {
        return this.parser.errExpr();
      }
    }
    public hkmc2.syntax.Tree expr(Integer prec$19, Boolean lines$20) {
      scala.Option start$21 = null;
      hkmc2.syntax.Tree tmp$22 = null;
      start$21 = this.parseRule(prec$19, this.parser.rules().prefixRulesAllowIndentedBlock(), lines$20);
      tmp$22 = this.tree(start$21);
      return this.climb(tmp$22, prec$19, lines$20, true);
    }
    public <A> scala.Option<A> finish(hkmc2.syntax.ParseRule<A> rule$23, scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$24, Boolean skip$25) {
      Boolean scrut$26 = null;
      Object tmp$27 = null;
      scrut$26 = rule$23.emptyAlt().isDefined();
      Object match$28 = scrut$26;
      if (MlsRuntime.same(match$28, true)) {
        tmp$27 = rule$23.emptyAlt().get().apply();
        return new scala.Some(tmp$27);
      }
      else {
        Object match$29 = skip$25;
        if (MlsRuntime.same(match$29, true)) {
          this.parser.advance();
        }
        this.parser.expected(rule$23, input$24);
        return scala.Option.empty();
      }
    }
    public <A> scala.Option<A> tryExpr(Integer prec$30, hkmc2.syntax.ParseRule<A> rule$31, Boolean lines$32) {
      Boolean scrut$33 = null;
      hkmc2.syntax.Tree tmp$34 = null;
      scrut$33 = rule$31.exprAlt().isDefined();
      Object match$35 = scrut$33;
      if (MlsRuntime.same(match$35, true)) {
        tmp$34 = this.primary(prec$30, lines$32);
        return this.parser.afterExpr(rule$31, tmp$34, prec$30, lines$32);
      }
      else {
        return this.finish(rule$31, this.parser.current(), false);
      }
    }
    public <A> scala.Option<A> parseRule(Integer prec$36, hkmc2.syntax.ParseRule<A> rule$37, Boolean lines$38) {
      scala.collection.immutable.List input$39 = null;
      hkmc2.syntax.IDENT id$40 = null;
      Boolean scrut$41 = null;
      hkmc2.syntax.IDENT id$42 = null;
      scala.Option found$43 = null;
      String scrut$44 = null;
      Boolean scrut$45 = null;
      Boolean scrut$46 = null;
      hkmc2.syntax.BRACKETS group$47 = null;
      Boolean scrut$48 = null;
      hkmc2.syntax.IDENT head$49 = null;
      hkmc2.syntax.IDENT id$50 = null;
      Boolean scrut$51 = null;
      Boolean tmp$52 = null;
      Boolean tmp$53 = null;
      Boolean tmp$54 = null;
      scala.collection.immutable.List tmp$55 = null;
      Boolean tmp$56 = null;
      Boolean tmp$57 = null;
      Object inlinedVal$58 = null;
      Boolean scrut$59 = null;
      input$39 = this.parser.skipSpaces();
      scrut$59 = input$39.isEmpty();
      Object match$60 = scrut$59;
      if (MlsRuntime.same(match$60, true)) {
        return this.finish(rule$37, input$39, false);
      }
      else {
        inlinedVal$58 = ((scala.Tuple2) (input$39.head()))._1();
        Object match$61 = inlinedVal$58;
        if (MlsRuntime.same(match$61, null)) {
          return this.finish(rule$37, input$39, false);
        }
        else if (match$61 instanceof hkmc2.syntax.NEWLINE$) {
          scala.collection.immutable.List input$62 = null;
          Object inlinedVal$63 = null;
          Boolean scrut$64 = null;
          input$62 = ((scala.collection.immutable.List) (input$39.tail()));
          scrut$64 = input$62.isEmpty();
          Object match$65 = scrut$64;
          if (MlsRuntime.same(match$65, true)) {
            inlinedVal$63 = null;
          }
          else {
            inlinedVal$63 = ((scala.Tuple2) (input$62.head()))._1();
          }
          Object match$66 = inlinedVal$63;
          if (match$66 instanceof hkmc2.syntax.IDENT) {
            id$40 = ((hkmc2.syntax.IDENT) (inlinedVal$63));
            scrut$41 = rule$37.kwAlts().contains(id$40.name());
            Object match$67 = scrut$41;
            if (MlsRuntime.same(match$67, true)) {
              this.parser.advance();
              return this.parseRule(prec$36, rule$37, lines$38);
            }
            else {
              return this.finish(rule$37, input$39, false);
            }
          }
          else {
            return this.finish(rule$37, input$39, false);
          }
        }
        else if (match$61 instanceof hkmc2.syntax.COMMA$) {
          scala.collection.immutable.List input$68 = null;
          Object inlinedVal$69 = null;
          Boolean scrut$70 = null;
          input$68 = ((scala.collection.immutable.List) (input$39.tail()));
          scrut$70 = input$68.isEmpty();
          Object match$71 = scrut$70;
          if (MlsRuntime.same(match$71, true)) {
            inlinedVal$69 = null;
          }
          else {
            inlinedVal$69 = ((scala.Tuple2) (input$68.head()))._1();
          }
          Object match$72 = inlinedVal$69;
          if (match$72 instanceof hkmc2.syntax.IDENT) {
            id$50 = ((hkmc2.syntax.IDENT) (inlinedVal$69));
            scrut$51 = rule$37.kwAlts().contains(id$50.name());
            Object match$73 = scrut$51;
            if (MlsRuntime.same(match$73, true)) {
              this.parser.advance();
              return this.parseRule(prec$36, rule$37, lines$38);
            }
            else {
              return this.finish(rule$37, input$39, false);
            }
          }
          else {
            return this.finish(rule$37, input$39, false);
          }
        }
        else if (match$61 instanceof hkmc2.syntax.IDENT) {
          id$42 = ((hkmc2.syntax.IDENT) (inlinedVal$58));
          found$43 = hkmc2.syntax.Keyword.all().get(id$42.name());
          tmp$52 = hkmc2.syntax.Parser.isKey(id$42, ((scala.collection.immutable.List) (input$39.tail())));
          Object match$74 = tmp$52;
          if (MlsRuntime.same(match$74, false)) {
            tmp$53 = found$43.isEmpty();
            Object match$75 = tmp$53;
            if (MlsRuntime.same(match$75, false)) {
              tmp$54 = MlsRuntime.same(id$42.name(), ":");
              Object match$76 = tmp$54;
              if (MlsRuntime.same(match$76, true)) {
                return this.tryExpr(prec$36, rule$37, lines$38);
              }
              else {
                scrut$44 = id$42.name();
                Object match$77 = scrut$44;
                if (MlsRuntime.same(match$77, "=")) {
                  scrut$46 = rule$37.exprAlt().isDefined();
                  Object match$78 = scrut$46;
                  if (MlsRuntime.same(match$78, true)) {
                    scrut$45 = rule$37.kwAlts().contains("=");
                    Object match$79 = scrut$45;
                    if (MlsRuntime.same(match$79, false)) {
                      return this.tryExpr(prec$36, rule$37, lines$38);
                    }
                    else {
                      return this.parseKeyword(prec$36, rule$37, lines$38, input$39, ((hkmc2.syntax.Keyword) (found$43.get())));
                    }
                  }
                  else {
                    return this.parseKeyword(prec$36, rule$37, lines$38, input$39, ((hkmc2.syntax.Keyword) (found$43.get())));
                  }
                }
                else {
                  return this.parseKeyword(prec$36, rule$37, lines$38, input$39, ((hkmc2.syntax.Keyword) (found$43.get())));
                }
              }
            }
            else {
              return this.tryExpr(prec$36, rule$37, lines$38);
            }
          }
          else {
            return this.tryExpr(prec$36, rule$37, lines$38);
          }
        }
        else if (match$61 instanceof hkmc2.syntax.BRACKETS) {
          Boolean inlinedVal$80 = null;
          hkmc2.syntax.BracketKind scrut$81 = null;
          group$47 = ((hkmc2.syntax.BRACKETS) (inlinedVal$58));
          Object match$82 = group$47;
          if (match$82 instanceof hkmc2.syntax.BRACKETS) {
            scrut$81 = group$47.k();
            Object match$83 = scrut$81;
            if (match$83 instanceof hkmc2.syntax.BracketKind.Indent$) {
              inlinedVal$80 = true;
            }
            else if (match$83 instanceof hkmc2.syntax.BracketKind.Curly$) {
              inlinedVal$80 = true;
            }
            else {
              inlinedVal$80 = false;
            }
            Object match$84 = inlinedVal$80;
            if (MlsRuntime.same(match$84, true)) {
              scrut$48 = rule$37.blkAlt().isDefined();
              Object match$85 = scrut$48;
              if (MlsRuntime.same(match$85, true)) {
                this.parser.advance();
                return this.parser.blockRule(rule$37, input$39, prec$36);
              }
              else {
                Object inlinedVal$86 = null;
                Boolean scrut$87 = null;
                tmp$55 = hkmc2.syntax.Parser.bracketContents(group$47);
                scrut$87 = tmp$55.isEmpty();
                Object match$88 = scrut$87;
                if (MlsRuntime.same(match$88, true)) {
                  inlinedVal$86 = null;
                }
                else {
                  inlinedVal$86 = ((scala.Tuple2) (tmp$55.head()))._1();
                }
                Object match$89 = inlinedVal$86;
                if (match$89 instanceof hkmc2.syntax.LITVAL) {
                  this.parser.advance();
                  return this.parser.nestedRule(rule$37, input$39, prec$36);
                }
                else if (match$89 instanceof hkmc2.syntax.IDENT) {
                  head$49 = ((hkmc2.syntax.IDENT) (inlinedVal$86));
                  tmp$56 = rule$37.kwAlts().contains(head$49.name());
                  Object match$90 = tmp$56;
                  if (MlsRuntime.same(match$90, false)) {
                    tmp$57 = rule$37.exprAlt().isDefined();
                    Object match$91 = tmp$57;
                    if (MlsRuntime.same(match$91, true)) {
                      this.parser.advance();
                      return this.parser.nestedRule(rule$37, input$39, prec$36);
                    }
                    else {
                      return this.finish(rule$37, input$39, true);
                    }
                  }
                  else {
                    this.parser.advance();
                    return this.parser.nestedRule(rule$37, input$39, prec$36);
                  }
                }
                else {
                  return this.finish(rule$37, input$39, true);
                }
              }
            }
            else {
              return this.tryExpr(prec$36, rule$37, false);
            }
          }
          else {
            return this.tryExpr(prec$36, rule$37, false);
          }
        }
        else {
          return this.tryExpr(prec$36, rule$37, false);
        }
      }
    }
    public <A> scala.Option<A> parseKeyword(Integer prec$92, hkmc2.syntax.ParseRule<A> rule$93, Boolean lines$94, scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$95, hkmc2.syntax.Keyword kw$96) {
      scala.Some loc$97 = null;
      scala.Option alternative$98 = null;
      Boolean scrut$99 = null;
      hkmc2.syntax.ParseRule rest$100 = null;
      scala.collection.immutable.List next$101 = null;
      Boolean scrut$102 = null;
      Boolean scrut$103 = null;
      scala.Option prefix$104 = null;
      Boolean scrut$105 = null;
      hkmc2.syntax.ParseRule start$106 = null;
      scala.collection.immutable.List next$107 = null;
      Boolean scrut$108 = null;
      hkmc2.syntax.Tree tmp$109 = null;
      scala.Option tmp$110 = null;
      Boolean tmp$111 = null;
      hkmc2.syntax.Tree tmp$112 = null;
      loc$97 = new scala.Some(input$95.head()._2());
      alternative$98 = rule$93.getKwAlt(kw$96, loc$97);
      scrut$99 = alternative$98.isDefined();
      Object match$113 = scrut$99;
      if (MlsRuntime.same(match$113, true)) {
        Integer inlinedVal$114 = null;
        Object inlinedVal$115 = null;
        hkmc2.syntax.BRACKETS group$116 = null;
        hkmc2.syntax.BracketKind scrut$117 = null;
        Boolean scrut$118 = null;
        Boolean scrut$119 = null;
        this.parser.advance();
        rest$100 = ((hkmc2.syntax.ParseRule) (alternative$98.get()));
        scrut$119 = kw$96.rightPrec().isDefined();
        Object match$120 = scrut$119;
        if (MlsRuntime.same(match$120, true)) {
          inlinedVal$114 = ((Integer) (kw$96.rightPrec().get()));
        }
        else {
          inlinedVal$114 = 1;
        }
        next$101 = this.parser.skipSpaces();
        scrut$118 = next$101.isEmpty();
        Object match$121 = scrut$118;
        if (MlsRuntime.same(match$121, true)) {
          inlinedVal$115 = null;
        }
        else {
          inlinedVal$115 = ((scala.Tuple2) (next$101.head()))._1();
        }
        Object match$122 = inlinedVal$115;
        if (match$122 instanceof hkmc2.syntax.BRACKETS) {
          group$116 = ((hkmc2.syntax.BRACKETS) (inlinedVal$115));
          scrut$117 = group$116.k();
          Object match$123 = scrut$117;
          if (match$123 instanceof hkmc2.syntax.BracketKind.Indent$) {
            scrut$102 = rest$100.blkAlt().isEmpty();
            Object match$124 = scrut$102;
            if (MlsRuntime.same(match$124, true)) {
              this.parser.advance();
              return this.parser.nestedRule(rest$100, next$101, inlinedVal$114);
            }
            else {
              return this.parseRule(inlinedVal$114, rest$100, lines$94);
            }
          }
          else if (match$123 instanceof hkmc2.syntax.BracketKind.Curly$) {
            scrut$102 = rest$100.blkAlt().isEmpty();
            Object match$125 = scrut$102;
            if (MlsRuntime.same(match$125, true)) {
              this.parser.advance();
              return this.parser.nestedRule(rest$100, next$101, inlinedVal$114);
            }
            else {
              return this.parseRule(inlinedVal$114, rest$100, lines$94);
            }
          }
          else {
            return this.parseRule(inlinedVal$114, rest$100, lines$94);
          }
        }
        else {
          return this.parseRule(inlinedVal$114, rest$100, lines$94);
        }
      }
      else {
        scrut$103 = rule$93.exprAlt().isDefined();
        Object match$126 = scrut$103;
        if (MlsRuntime.same(match$126, true)) {
          this.parser.advance();
          prefix$104 = this.parser.rules().prefixRules().getKwAlt(kw$96, loc$97);
          scrut$105 = prefix$104.isDefined();
          Object match$127 = scrut$105;
          if (MlsRuntime.same(match$127, true)) {
            Object inlinedVal$128 = null;
            Boolean inlinedVal$129 = null;
            hkmc2.syntax.BRACKETS group$130 = null;
            hkmc2.syntax.BracketKind scrut$131 = null;
            Boolean scrut$132 = null;
            start$106 = ((hkmc2.syntax.ParseRule) (prefix$104.get()));
            next$107 = this.parser.skipSpaces();
            scrut$132 = next$107.isEmpty();
            Object match$133 = scrut$132;
            if (MlsRuntime.same(match$133, true)) {
              inlinedVal$128 = null;
            }
            else {
              inlinedVal$128 = ((scala.Tuple2) (next$107.head()))._1();
            }
            Object match$134 = inlinedVal$128;
            if (match$134 instanceof hkmc2.syntax.BRACKETS) {
              group$130 = ((hkmc2.syntax.BRACKETS) (inlinedVal$128));
              scrut$131 = group$130.k();
              Object match$135 = scrut$131;
              if (match$135 instanceof hkmc2.syntax.BracketKind.Indent$) {
                inlinedVal$129 = true;
              }
              else if (match$135 instanceof hkmc2.syntax.BracketKind.Curly$) {
                inlinedVal$129 = true;
              }
              else {
                inlinedVal$129 = false;
              }
            }
            else {
              inlinedVal$129 = false;
            }
            $03c3$0024x$136: {
              Object match$137 = inlinedVal$129;
              if (MlsRuntime.same(match$137, true)) {
                scrut$108 = start$106.blkAlt().isEmpty();
                Object match$138 = scrut$108;
                if (MlsRuntime.same(match$138, true)) {
                  Object match$139 = start$106.kwAlts().nonEmpty();
                  if (MlsRuntime.same(match$139, false)) {
                    tmp$111 = start$106.exprAlt().isDefined();
                    Object match$140 = tmp$111;
                    if (MlsRuntime.same(match$140, true)) {
                      this.parser.advance();
                      tmp$109 = this.parser.prefixBlock(start$106, next$107);
                      break $03c3$0024x$136;
                    }
                    else {
                    }
                  }
                  else {
                    this.parser.advance();
                    tmp$109 = this.parser.prefixBlock(start$106, next$107);
                    break $03c3$0024x$136;
                  }
                }
                else {
                }
              }
              tmp$110 = this.parseRule(kw$96.rightPrecOrMin(), start$106, lines$94);
              tmp$109 = this.tree(tmp$110);
            }
            tmp$112 = this.climb(tmp$109, prec$92, lines$94, true);
            return this.parser.afterExpr(rule$93, tmp$112, prec$92, lines$94);
          }
          else {
            return this.finish(rule$93, input$95, true);
          }
        }
        else {
          return this.finish(rule$93, input$95, true);
        }
      }
    }
    public scala.collection.immutable.List<hkmc2.syntax.Tree> more(hkmc2.syntax.ParseRule<hkmc2.syntax.Tree> grammar$141, Boolean lines$142) {
      scala.collection.immutable.List tmp$143 = null;
      Object inlinedVal$144 = null;
      Boolean scrut$145 = null;
      tmp$143 = this.parser.skipSpaces();
      scrut$145 = tmp$143.isEmpty();
      Object match$146 = scrut$145;
      if (MlsRuntime.same(match$146, true)) {
        inlinedVal$144 = null;
      }
      else {
        inlinedVal$144 = ((scala.Tuple2) (tmp$143.head()))._1();
      }
      Object match$147 = inlinedVal$144;
      if (match$147 instanceof hkmc2.syntax.COMMA$) {
        this.parser.advance();
        return this.statements(grammar$141, ((scala.collection.immutable.List) (scala.collection.immutable.Nil$.MODULE$)), lines$142);
      }
      else if (match$147 instanceof hkmc2.syntax.NEWLINE$) {
        Object match$148 = lines$142;
        if (MlsRuntime.same(match$148, true)) {
          this.parser.advance();
          return this.statements(grammar$141, ((scala.collection.immutable.List) (scala.collection.immutable.Nil$.MODULE$)), lines$142);
        }
        else {
          return ((scala.collection.immutable.List) (scala.collection.immutable.Nil$.MODULE$));
        }
      }
      else {
        return ((scala.collection.immutable.List) (scala.collection.immutable.Nil$.MODULE$));
      }
    }
    public scala.collection.immutable.List<hkmc2.syntax.Tree> entry(hkmc2.syntax.Tree lhs$149, hkmc2.syntax.ParseRule<hkmc2.syntax.Tree> grammar$150, scala.collection.immutable.List<hkmc2.syntax.Tree> annotations$151, Boolean lines$152) {
      hkmc2.syntax.IDENT id$153 = null;
      String scrut$154 = null;
      hkmc2.syntax.Tree annotated$155 = null;
      hkmc2.syntax.Tree tmp$156 = null;
      hkmc2.syntax.Tree tmp$157 = null;
      scala.collection.immutable.List tmp$158 = null;
      scala.collection.immutable.List input$159 = null;
      Object inlinedVal$160 = null;
      Boolean scrut$161 = null;
      input$159 = this.parser.current();
      scrut$161 = input$159.isEmpty();
      Object match$162 = scrut$161;
      if (MlsRuntime.same(match$162, true)) {
        inlinedVal$160 = null;
      }
      else {
        inlinedVal$160 = ((scala.Tuple2) (input$159.head()))._1();
      }
      Object match$163 = inlinedVal$160;
      if (match$163 instanceof hkmc2.syntax.IDENT) {
        id$153 = ((hkmc2.syntax.IDENT) (inlinedVal$160));
        scrut$154 = id$153.name();
        Object match$164 = scrut$154;
        if (MlsRuntime.same(match$164, "=")) {
          this.parser.advance();
          tmp$156 = this.expr(1, lines$152);
          tmp$157 = hkmc2.syntax.Tree.Def.apply(lhs$149, tmp$156);
        }
        else {
          tmp$157 = lhs$149;
        }
      }
      else {
        tmp$157 = lhs$149;
      }
      annotated$155 = hkmc2.syntax.Parser.annotate(annotations$151, tmp$157);
      tmp$158 = this.more(grammar$150, lines$152);
      return ((scala.collection.immutable.List) (((scala.collection.SeqOps) (tmp$158)).prepended(annotated$155)));
    }
    public scala.collection.immutable.List<hkmc2.syntax.Tree> statements(hkmc2.syntax.ParseRule<hkmc2.syntax.Tree> grammar$165, scala.collection.immutable.List<hkmc2.syntax.Tree> annotations$166, Boolean lines$167) {
      scala.collection.immutable.List input$168 = null;
      Boolean scrut$169 = null;
      hkmc2.syntax.BRACKETS br$170 = null;
      scala.collection.immutable.List group$171 = null;
      hkmc2.syntax.BracketKind scrut$172 = null;
      hkmc2.syntax.IDENT id$173 = null;
      hkmc2.syntax.IDENT next$174 = null;
      hkmc2.syntax.Tree a$175 = null;
      Boolean scrut$176 = null;
      Boolean scrut$177 = null;
      String scrut$178 = null;
      hkmc2.syntax.IDENT id$179 = null;
      scala.Option found$180 = null;
      Boolean scrut$181 = null;
      Boolean scrut$182 = null;
      Boolean scrut$183 = null;
      Boolean scrut$184 = null;
      Boolean tmp$185 = null;
      scala.collection.immutable.List tmp$186 = null;
      scala.Option tmp$187 = null;
      hkmc2.syntax.Tree tmp$188 = null;
      scala.Option tmp$189 = null;
      hkmc2.syntax.Tree tmp$190 = null;
      scala.Option tmp$191 = null;
      hkmc2.syntax.Tree tmp$192 = null;
      scala.collection.immutable.List tmp$193 = null;
      hkmc2.syntax.Tree tmp$194 = null;
      Object tmp$195 = null;
      scala.Option tmp$196 = null;
      hkmc2.syntax.Tree tmp$197 = null;
      Object inlinedVal$198 = null;
      Boolean scrut$199 = null;
      input$168 = this.parser.current();
      scrut$199 = input$168.isEmpty();
      Object match$200 = scrut$199;
      if (MlsRuntime.same(match$200, true)) {
        inlinedVal$198 = null;
      }
      else {
        inlinedVal$198 = ((scala.Tuple2) (input$168.head()))._1();
      }
      scrut$169 = input$168.isEmpty();
      Object match$201 = scrut$169;
      if (MlsRuntime.same(match$201, true)) {
        return ((scala.collection.immutable.List) (scala.collection.immutable.Nil$.MODULE$));
      }
      else {
        Boolean inlinedVal$202 = null;
        Object match$203 = inlinedVal$198;
        if (match$203 instanceof hkmc2.syntax.COMMA$) {
          inlinedVal$202 = true;
        }
        else if (match$203 instanceof hkmc2.syntax.NEWLINE$) {
          inlinedVal$202 = lines$167;
        }
        else {
          inlinedVal$202 = false;
        }
        Object match$204 = inlinedVal$202;
        if (MlsRuntime.same(match$204, false)) {
          tmp$185 = MlsRuntime.same(inlinedVal$198, hkmc2.syntax.SPACE$.MODULE$);
          Object match$205 = tmp$185;
          if (MlsRuntime.same(match$205, true)) {
            this.parser.advance();
            return this.statements(grammar$165, annotations$166, lines$167);
          }
          else {
            Object match$206 = inlinedVal$198;
            if (match$206 instanceof hkmc2.syntax.BRACKETS) {
              br$170 = ((hkmc2.syntax.BRACKETS) (inlinedVal$198));
              scrut$172 = br$170.k();
              Object match$207 = scrut$172;
              if (match$207 instanceof hkmc2.syntax.BracketKind.Indent$) {
                this.parser.advance();
                group$171 = this.parser.nestedStatements(input$168, grammar$165, annotations$166, true);
                tmp$186 = this.more(grammar$165, lines$167);
                return ((scala.collection.immutable.List) (((scala.collection.SeqOps) (group$171)).appendedAll(tmp$186)));
              }
              else {
                tmp$187 = this.tryExpr(1, grammar$165, lines$167);
                tmp$188 = this.tree(tmp$187);
                return this.entry(tmp$188, grammar$165, annotations$166, lines$167);
              }
            }
            else if (match$206 instanceof hkmc2.syntax.IDENT) {
              id$173 = ((hkmc2.syntax.IDENT) (inlinedVal$198));
              scrut$178 = id$173.name();
              Object match$208 = scrut$178;
              if (MlsRuntime.same(match$208, "@")) {
                scala.collection.immutable.List input$209 = null;
                Object inlinedVal$210 = null;
                Boolean scrut$211 = null;
                input$209 = ((scala.collection.immutable.List) (input$168.tail()));
                scrut$211 = input$209.isEmpty();
                Object match$212 = scrut$211;
                if (MlsRuntime.same(match$212, true)) {
                  inlinedVal$210 = null;
                }
                else {
                  inlinedVal$210 = ((scala.Tuple2) (input$209.head()))._1();
                }
                Object match$213 = inlinedVal$210;
                if (match$213 instanceof hkmc2.syntax.IDENT) {
                  next$174 = ((hkmc2.syntax.IDENT) (inlinedVal$210));
                  scrut$177 = next$174.symbolic();
                  Object match$214 = scrut$177;
                  if (MlsRuntime.same(match$214, false)) {
                    a$175 = this.parser.annotation(input$168);
                    tmp$193 = this.parser.skipSpaces();
                    scrut$176 = tmp$193.isEmpty();
                    Object match$215 = scrut$176;
                    if (MlsRuntime.same(match$215, true)) {
                      tmp$194 = this.parser.loneAnnotation(grammar$165, a$175);
                      return ((scala.collection.immutable.List) (((scala.collection.SeqOps) (scala.collection.immutable.Nil$.MODULE$)).prepended(tmp$194)));
                    }
                    else {
                      tmp$195 = ((scala.collection.SeqOps) (annotations$166)).prepended(a$175);
                      return this.statements(grammar$165, ((scala.collection.immutable.List) (tmp$195)), lines$167);
                    }
                  }
                  else {
                  }
                }
                else {
                }
              }
              id$179 = ((hkmc2.syntax.IDENT) (inlinedVal$198));
              scrut$184 = (!MlsRuntime.same(id$179.name(), ":"));
              Object match$216 = scrut$184;
              if (MlsRuntime.same(match$216, true)) {
                scrut$183 = (!MlsRuntime.same(id$179.name(), "="));
                Object match$217 = scrut$183;
                if (MlsRuntime.same(match$217, true)) {
                  scrut$182 = hkmc2.syntax.Parser.isKey(id$179, ((scala.collection.immutable.List) (input$168.tail())));
                  Object match$218 = scrut$182;
                  if (MlsRuntime.same(match$218, false)) {
                    found$180 = hkmc2.syntax.Keyword.all().get(id$179.name());
                    scrut$181 = found$180.isDefined();
                    Object match$219 = scrut$181;
                    if (MlsRuntime.same(match$219, true)) {
                      return this.keywordEntry(grammar$165, annotations$166, lines$167, input$168, ((hkmc2.syntax.Keyword) (found$180.get())));
                    }
                    else {
                      tmp$191 = this.tryExpr(1, grammar$165, lines$167);
                      tmp$192 = this.tree(tmp$191);
                      return this.entry(tmp$192, grammar$165, annotations$166, lines$167);
                    }
                  }
                  else {
                  }
                }
                else {
                }
              }
              tmp$189 = this.tryExpr(1, grammar$165, lines$167);
              tmp$190 = this.tree(tmp$189);
              return this.entry(tmp$190, grammar$165, annotations$166, lines$167);
            }
            else {
              tmp$196 = this.tryExpr(1, grammar$165, lines$167);
              tmp$197 = this.tree(tmp$196);
              return this.entry(tmp$197, grammar$165, annotations$166, lines$167);
            }
          }
        }
        else {
          this.parser.advance();
          return this.statements(grammar$165, annotations$166, lines$167);
        }
      }
    }
    public scala.collection.immutable.List<hkmc2.syntax.Tree> keywordEntry(hkmc2.syntax.ParseRule<hkmc2.syntax.Tree> grammar$220, scala.collection.immutable.List<hkmc2.syntax.Tree> annotations$221, Boolean lines$222, scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$223, hkmc2.syntax.Keyword kw$224) {
      scala.Some loc$225 = null;
      scala.Option alternative$226 = null;
      Boolean scrut$227 = null;
      hkmc2.syntax.ParseRule sub$228 = null;
      scala.collection.immutable.List next$229 = null;
      scala.collection.immutable.List group$230 = null;
      Boolean scrut$231 = null;
      hkmc2.syntax.Tree head$232 = null;
      Boolean scrut$233 = null;
      scala.collection.immutable.List next$234 = null;
      scala.Option prefix$235 = null;
      Boolean scrut$236 = null;
      hkmc2.syntax.ParseRule sub$237 = null;
      Boolean scrut$238 = null;
      scala.collection.immutable.List group$239 = null;
      hkmc2.syntax.Tree head$240 = null;
      hkmc2.syntax.Tree result$241 = null;
      scala.Option tmp$242 = null;
      hkmc2.syntax.Tree tmp$243 = null;
      scala.collection.immutable.List tmp$244 = null;
      scala.collection.immutable.List tmp$245 = null;
      scala.Option tmp$246 = null;
      hkmc2.syntax.Tree tmp$247 = null;
      scala.Option tmp$248 = null;
      this.parser.advance();
      loc$225 = new scala.Some(input$223.head()._2());
      alternative$226 = grammar$220.getKwAlt(kw$224, loc$225);
      scrut$227 = alternative$226.isDefined();
      Object match$249 = scrut$227;
      if (MlsRuntime.same(match$249, true)) {
        Object inlinedVal$250 = null;
        Boolean inlinedVal$251 = null;
        Integer inlinedVal$252 = null;
        Boolean scrut$253 = null;
        hkmc2.syntax.BRACKETS group$254 = null;
        hkmc2.syntax.BracketKind scrut$255 = null;
        Boolean scrut$256 = null;
        sub$228 = ((hkmc2.syntax.ParseRule) (alternative$226.get()));
        next$229 = this.parser.skipSpaces();
        scrut$256 = next$229.isEmpty();
        Object match$257 = scrut$256;
        if (MlsRuntime.same(match$257, true)) {
          inlinedVal$250 = null;
        }
        else {
          inlinedVal$250 = ((scala.Tuple2) (next$229.head()))._1();
        }
        Object match$258 = inlinedVal$250;
        if (match$258 instanceof hkmc2.syntax.BRACKETS) {
          group$254 = ((hkmc2.syntax.BRACKETS) (inlinedVal$250));
          scrut$255 = group$254.k();
          Object match$259 = scrut$255;
          if (match$259 instanceof hkmc2.syntax.BracketKind.Indent$) {
            inlinedVal$251 = true;
          }
          else if (match$259 instanceof hkmc2.syntax.BracketKind.Curly$) {
            inlinedVal$251 = true;
          }
          else {
            inlinedVal$251 = false;
          }
        }
        else {
          inlinedVal$251 = false;
        }
        Object match$260 = inlinedVal$251;
        if (MlsRuntime.same(match$260, true)) {
          scrut$231 = sub$228.blkAlt().isEmpty();
          Object match$261 = scrut$231;
          if (MlsRuntime.same(match$261, true)) {
            this.parser.advance();
            group$230 = this.parser.keywordStatements(next$229, sub$228, annotations$221, lines$222);
            tmp$244 = this.more(grammar$220, lines$222);
            return ((scala.collection.immutable.List) (((scala.collection.SeqOps) (group$230)).appendedAll(tmp$244)));
          }
          else {
          }
        }
        scrut$253 = kw$224.rightPrec().isDefined();
        Object match$262 = scrut$253;
        if (MlsRuntime.same(match$262, true)) {
          inlinedVal$252 = ((Integer) (kw$224.rightPrec().get()));
        }
        else {
          inlinedVal$252 = 1;
        }
        tmp$242 = this.parseRule(inlinedVal$252, sub$228, lines$222);
        head$232 = this.tree(tmp$242);
        tmp$243 = this.climb(head$232, 1, lines$222, true);
        return this.entry(tmp$243, grammar$220, annotations$221, lines$222);
      }
      else {
        scrut$233 = grammar$220.exprAlt().isDefined();
        Object match$263 = scrut$233;
        if (MlsRuntime.same(match$263, true)) {
          Object inlinedVal$264 = null;
          Boolean inlinedVal$265 = null;
          hkmc2.syntax.BRACKETS group$266 = null;
          hkmc2.syntax.BracketKind scrut$267 = null;
          Boolean scrut$268 = null;
          next$234 = this.parser.skipSpaces();
          scrut$268 = next$234.isEmpty();
          Object match$269 = scrut$268;
          if (MlsRuntime.same(match$269, true)) {
            inlinedVal$264 = null;
          }
          else {
            inlinedVal$264 = ((scala.Tuple2) (next$234.head()))._1();
          }
          Object match$270 = inlinedVal$264;
          if (match$270 instanceof hkmc2.syntax.BRACKETS) {
            group$266 = ((hkmc2.syntax.BRACKETS) (inlinedVal$264));
            scrut$267 = group$266.k();
            Object match$271 = scrut$267;
            if (match$271 instanceof hkmc2.syntax.BracketKind.Indent$) {
              inlinedVal$265 = true;
            }
            else if (match$271 instanceof hkmc2.syntax.BracketKind.Curly$) {
              inlinedVal$265 = true;
            }
            else {
              inlinedVal$265 = false;
            }
          }
          else {
            inlinedVal$265 = false;
          }
          Object match$272 = inlinedVal$265;
          if (MlsRuntime.same(match$272, true)) {
            this.parser.advance();
          }
          prefix$235 = this.parser.rules().prefixRules().getKwAlt(kw$224, loc$225);
          scrut$236 = prefix$235.isDefined();
          Object match$273 = scrut$236;
          if (MlsRuntime.same(match$273, true)) {
            sub$237 = ((hkmc2.syntax.ParseRule) (prefix$235.get()));
            Object match$274 = inlinedVal$265;
            if (MlsRuntime.same(match$274, true)) {
              scrut$238 = sub$237.blkAlt().isDefined();
              Object match$275 = scrut$238;
              if (MlsRuntime.same(match$275, true)) {
                return this.unexpected(grammar$220, input$223, annotations$221, lines$222);
              }
              else {
                group$239 = this.parser.prefixedStatements(next$234, sub$237, grammar$220, annotations$221, lines$222);
                tmp$245 = this.more(grammar$220, lines$222);
                return ((scala.collection.immutable.List) (((scala.collection.SeqOps) (group$239)).appendedAll(tmp$245)));
              }
            }
            else {
              tmp$246 = this.parseRule(1, sub$237, lines$222);
              tmp$247 = this.tree(tmp$246);
              head$240 = this.climb(tmp$247, 1, lines$222, true);
              tmp$248 = this.parser.afterExpr(grammar$220, head$240, 1, lines$222);
              result$241 = this.tree(tmp$248);
              return this.entry(result$241, grammar$220, annotations$221, lines$222);
            }
          }
          else {
            return this.unexpected(grammar$220, input$223, annotations$221, lines$222);
          }
        }
        else {
          return this.unexpected(grammar$220, input$223, annotations$221, lines$222);
        }
      }
    }
    public scala.collection.immutable.List<hkmc2.syntax.Tree> unexpected(hkmc2.syntax.ParseRule<hkmc2.syntax.Tree> grammar$276, scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$277, scala.collection.immutable.List<hkmc2.syntax.Tree> annotations$278, Boolean lines$279) {
      hkmc2.syntax.Tree error$280 = null;
      scala.collection.immutable.List tmp$281 = null;
      this.parser.expected(grammar$276, input$277);
      error$280 = hkmc2.syntax.Parser.annotate(annotations$278, this.parser.errExpr());
      tmp$281 = this.more(grammar$276, lines$279);
      return ((scala.collection.immutable.List) (((scala.collection.SeqOps) (tmp$281)).prepended(error$280)));
    }
    public hkmc2.syntax.Tree.Ident ident(String name$282, scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$283) {
      hkmc2.syntax.Tree.Ident tmp$284 = null;
      scala.Some tmp$285 = null;
      tmp$284 = hkmc2.syntax.Tree.Ident.apply(name$282);
      tmp$285 = new scala.Some(input$283.head()._2());
      return ((hkmc2.syntax.Tree.Ident) (tmp$284.withLoc(tmp$285)));
    }
    public hkmc2.syntax.Tree primary(Integer prec$286, Boolean lines$287) {
      scala.collection.immutable.List input$288 = null;
      hkmc2.syntax.LITVAL literal$289 = null;
      hkmc2.AutoLocated atom$290 = null;
      hkmc2.syntax.IDENT id$291 = null;
      Boolean scrut$292 = null;
      Boolean scrut$293 = null;
      String scrut$294 = null;
      hkmc2.syntax.IDENT next$295 = null;
      Boolean scrut$296 = null;
      hkmc2.syntax.Tree.Ident op$297 = null;
      Boolean scrut$298 = null;
      Boolean scrut$299 = null;
      scala.Some tmp$300 = null;
      hkmc2.syntax.Tree.Ident tmp$301 = null;
      scala.collection.immutable.List tmp$302 = null;
      scala.Tuple2 tmp$303 = null;
      hkmc2.syntax.Tree tmp$304 = null;
      hkmc2.syntax.Tree tmp$305 = null;
      Object inlinedVal$306 = null;
      Boolean scrut$307 = null;
      input$288 = this.parser.skipSpaces();
      scrut$307 = input$288.isEmpty();
      Object match$308 = scrut$307;
      if (MlsRuntime.same(match$308, true)) {
        inlinedVal$306 = null;
      }
      else {
        inlinedVal$306 = ((scala.Tuple2) (input$288.head()))._1();
      }
      Object match$309 = inlinedVal$306;
      if (match$309 instanceof hkmc2.syntax.LITVAL) {
        literal$289 = ((hkmc2.syntax.LITVAL) (inlinedVal$306));
        this.parser.advance();
        tmp$300 = new scala.Some(((scala.Tuple2) (input$288.head()))._2());
        atom$290 = literal$289.value().asTree().withLoc(tmp$300);
        return this.climb(((hkmc2.syntax.Tree) (atom$290)), prec$286, lines$287, true);
      }
      else if (match$309 instanceof hkmc2.syntax.IDENT) {
        id$291 = ((hkmc2.syntax.IDENT) (inlinedVal$306));
        scrut$292 = hkmc2.syntax.Parser.isKey(id$291, ((scala.collection.immutable.List) (input$288.tail())));
        Object match$310 = scrut$292;
        if (MlsRuntime.same(match$310, true)) {
          this.parser.advance();
          tmp$301 = this.ident(id$291.name(), input$288);
          return this.climb(tmp$301, prec$286, lines$287, true);
        }
        else {
          scrut$293 = hkmc2.syntax.Keyword.all().contains(id$291.name());
          Object match$311 = scrut$293;
          if (MlsRuntime.same(match$311, true)) {
            return this.parser.specialAtom(prec$286, lines$287);
          }
          else {
            scrut$294 = id$291.name();
            Object match$312 = scrut$294;
            if (MlsRuntime.same(match$312, "@")) {
              scala.collection.immutable.List input$313 = null;
              Object inlinedVal$314 = null;
              Boolean scrut$315 = null;
              input$313 = ((scala.collection.immutable.List) (input$288.tail()));
              scrut$315 = input$313.isEmpty();
              Object match$316 = scrut$315;
              if (MlsRuntime.same(match$316, true)) {
                inlinedVal$314 = null;
              }
              else {
                inlinedVal$314 = ((scala.Tuple2) (input$313.head()))._1();
              }
              Object match$317 = inlinedVal$314;
              if (match$317 instanceof hkmc2.syntax.IDENT) {
                next$295 = ((hkmc2.syntax.IDENT) (inlinedVal$314));
                scrut$296 = next$295.symbolic();
                Object match$318 = scrut$296;
                if (MlsRuntime.same(match$318, false)) {
                  return this.parser.specialAtom(prec$286, lines$287);
                }
                else {
                }
              }
              else {
              }
            }
            this.parser.advance();
            op$297 = this.ident(id$291.name(), input$288);
            scrut$298 = id$291.symbolic();
            Object match$319 = scrut$298;
            if (MlsRuntime.same(match$319, true)) {
              tmp$302 = this.parser.skipSpaces();
              scrut$299 = this.parser.startsPrefixOperand(tmp$302);
              Object match$320 = scrut$299;
              if (MlsRuntime.same(match$320, true)) {
                tmp$303 = hkmc2.syntax.Parser.opPrec(id$291.name());
                tmp$304 = this.expr(((Integer) (tmp$303._2())), lines$287);
                tmp$305 = hkmc2.syntax.Tree.PrefixOpApp.apply(op$297, tmp$304);
                return this.climb(tmp$305, prec$286, lines$287, true);
              }
              else {
                return this.climb(op$297, prec$286, lines$287, true);
              }
            }
            else {
              return this.climb(op$297, prec$286, lines$287, true);
            }
          }
        }
      }
      else {
        return this.parser.specialAtom(prec$286, lines$287);
      }
    }
    public hkmc2.syntax.Tree climb(hkmc2.syntax.Tree lhs$321, Integer prec$322, Boolean lines$323, Boolean spaces$324) {
      scala.collection.immutable.List input$325 = null;
      hkmc2.syntax.Tree.Sel sel$326 = null;
      String scrut$327 = null;
      hkmc2.syntax.SELECT sel$328 = null;
      hkmc2.syntax.Tree.Ident field$329 = null;
      Boolean scrut$330 = null;
      Boolean scrut$331 = null;
      hkmc2.syntax.BRACKETS group$332 = null;
      hkmc2.syntax.BracketKind scrut$333 = null;
      hkmc2.syntax.BRACKETS group$334 = null;
      hkmc2.AutoLocated args$335 = null;
      Boolean scrut$336 = null;
      hkmc2.syntax.BracketKind scrut$337 = null;
      hkmc2.syntax.IDENT id$338 = null;
      scala.Option found$339 = null;
      Boolean scrut$340 = null;
      Boolean scrut$341 = null;
      hkmc2.syntax.Tree tmp$342 = null;
      hkmc2.syntax.Tree tmp$343 = null;
      hkmc2.syntax.Tree tmp$344 = null;
      scala.collection.immutable.List tmp$345 = null;
      hkmc2.syntax.Tree tmp$346 = null;
      scala.Some tmp$347 = null;
      hkmc2.syntax.Tree tmp$348 = null;
      Object inlinedVal$349 = null;
      Boolean scrut$350 = null;
      input$325 = this.parser.current();
      scrut$350 = input$325.isEmpty();
      Object match$351 = scrut$350;
      if (MlsRuntime.same(match$351, true)) {
        return lhs$321;
      }
      else {
        inlinedVal$349 = ((scala.Tuple2) (input$325.head()))._1();
        Object match$352 = inlinedVal$349;
        if (MlsRuntime.same(match$352, null)) {
          return lhs$321;
        }
        else if (match$352 instanceof hkmc2.syntax.SPACE$) {
          Object match$353 = spaces$324;
          if (MlsRuntime.same(match$353, true)) {
            Object match$354 = lhs$321;
            if (match$354 instanceof hkmc2.syntax.Tree.Sel) {
              sel$326 = ((hkmc2.syntax.Tree.Sel) (lhs$321));
              scrut$327 = sel$326.name().name();
              Object match$355 = scrut$327;
              if (MlsRuntime.same(match$355, "ref")) {
                return this.parser.specialContinuation(lhs$321, prec$322, lines$323, spaces$324);
              }
              else {
              }
            }
            this.parser.advance();
            return this.climb(lhs$321, prec$322, lines$323, spaces$324);
          }
          else {
            return this.parser.specialContinuation(lhs$321, prec$322, lines$323, spaces$324);
          }
        }
        else if (match$352 instanceof hkmc2.syntax.SELECT) {
          sel$328 = ((hkmc2.syntax.SELECT) (inlinedVal$349));
          scrut$331 = (prec$322 <= hkmc2.syntax.Parser.SelPrec());
          Object match$356 = scrut$331;
          if (MlsRuntime.same(match$356, true)) {
            this.parser.advance();
            field$329 = this.ident(sel$328.name(), input$325);
            scrut$330 = sel$328.dynamic();
            Object match$357 = scrut$330;
            if (MlsRuntime.same(match$357, true)) {
              tmp$342 = hkmc2.syntax.Tree.DynAccess.apply(lhs$321, field$329, true);
              return this.climb(tmp$342, prec$322, lines$323, spaces$324);
            }
            else {
              tmp$342 = hkmc2.syntax.Tree.Sel.apply(lhs$321, field$329);
              return this.climb(tmp$342, prec$322, lines$323, spaces$324);
            }
          }
          else {
            return this.parser.specialContinuation(lhs$321, prec$322, lines$323, spaces$324);
          }
        }
        else if (match$352 instanceof hkmc2.syntax.BRACKETS) {
          group$332 = ((hkmc2.syntax.BRACKETS) (inlinedVal$349));
          scrut$333 = group$332.k();
          Object match$358 = scrut$333;
          if (match$358 instanceof hkmc2.syntax.BracketKind.Square$) {
            this.parser.advance();
            tmp$343 = this.parser.typeApplication(lhs$321, input$325);
            return this.climb(tmp$343, prec$322, lines$323, spaces$324);
          }
          else if (match$358 instanceof hkmc2.syntax.BracketKind.Angle$) {
            this.parser.advance();
            tmp$344 = this.parser.typeApplication(lhs$321, input$325);
            return this.climb(tmp$344, prec$322, lines$323, spaces$324);
          }
          else {
            group$334 = ((hkmc2.syntax.BRACKETS) (inlinedVal$349));
            scrut$337 = group$334.k();
            Object match$359 = scrut$337;
            if (match$359 instanceof hkmc2.syntax.BracketKind.Round$) {
              scrut$336 = (prec$322 <= hkmc2.syntax.Parser.AppPrec());
              Object match$360 = scrut$336;
              if (MlsRuntime.same(match$360, true)) {
                this.parser.advance();
                tmp$345 = this.parser.bracketedBlock(group$334);
                tmp$346 = hkmc2.syntax.Tree.Tup.apply(tmp$345);
                tmp$347 = new scala.Some(((scala.Tuple2) (input$325.head()))._2());
                args$335 = tmp$346.withLoc(tmp$347);
                tmp$348 = hkmc2.syntax.Tree.App.apply(lhs$321, ((hkmc2.syntax.Tree) (args$335)));
                return this.climb(tmp$348, prec$322, lines$323, spaces$324);
              }
              else {
                return this.parser.specialContinuation(lhs$321, prec$322, lines$323, spaces$324);
              }
            }
            else {
              return this.parser.specialContinuation(lhs$321, prec$322, lines$323, spaces$324);
            }
          }
        }
        else if (match$352 instanceof hkmc2.syntax.IDENT) {
          id$338 = ((hkmc2.syntax.IDENT) (inlinedVal$349));
          found$339 = hkmc2.syntax.Keyword.all().get(id$338.name());
          scrut$340 = found$339.isDefined();
          Object match$361 = scrut$340;
          if (MlsRuntime.same(match$361, true)) {
            return this.infix(lhs$321, prec$322, lines$323, spaces$324, input$325, ((hkmc2.syntax.Keyword) (found$339.get())));
          }
          else {
            scrut$341 = id$338.symbolic();
            Object match$362 = scrut$341;
            if (MlsRuntime.same(match$362, true)) {
              return this.operator(lhs$321, prec$322, lines$323, spaces$324, input$325, id$338.name());
            }
            else {
              return this.parser.exprJuxImpl(lhs$321, prec$322, false);
            }
          }
        }
        else {
          return this.parser.specialContinuation(lhs$321, prec$322, lines$323, spaces$324);
        }
      }
    }
    public hkmc2.syntax.Tree infix(hkmc2.syntax.Tree lhs$363, Integer prec$364, Boolean lines$365, Boolean spaces$366, scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$367, hkmc2.syntax.Keyword kw$368) {
      String scrut$369 = null;
      hkmc2.syntax.Tree args$370 = null;
      Boolean scrut$371 = null;
      String scrut$372 = null;
      Boolean scrut$373 = null;
      scala.Option alternative$374 = null;
      Boolean scrut$375 = null;
      Integer p$376 = null;
      hkmc2.syntax.Tree rhs$377 = null;
      scala.Option result$378 = null;
      Boolean scrut$379 = null;
      Boolean scrut$380 = null;
      scala.Some tmp$381 = null;
      Object tmp$382 = null;
      hkmc2.syntax.Tree tmp$383 = null;
      scrut$369 = kw$368.name();
      Object match$384 = scrut$369;
      if (MlsRuntime.same(match$384, "of")) {
        scrut$371 = (prec$364 <= hkmc2.syntax.Parser.AppPrec());
        Object match$385 = scrut$371;
        if (MlsRuntime.same(match$385, true)) {
          this.parser.advance();
          args$370 = hkmc2.syntax.Tree.Tup.apply(this.parser.blockMaybeIndented());
          tmp$383 = hkmc2.syntax.Tree.App.apply(lhs$363, args$370);
          return this.climb(tmp$383, prec$364, lines$365, spaces$366);
        }
        else {
        }
      }
      scrut$372 = kw$368.name();
      Object match$386 = scrut$372;
      if (MlsRuntime.same(match$386, "=>")) {
        return this.parser.specialContinuation(lhs$363, prec$364, lines$365, spaces$366);
      }
      else if (MlsRuntime.same(match$386, "->")) {
        return this.parser.specialContinuation(lhs$363, prec$364, lines$365, spaces$366);
      }
      else {
        scrut$373 = (kw$368.leftPrecOrMin() > prec$364);
        Object match$387 = scrut$373;
        if (MlsRuntime.same(match$387, true)) {
          tmp$381 = new scala.Some(input$367.head()._2());
          alternative$374 = this.parser.rules().infixRules().getKwAlt(kw$368, tmp$381);
          scrut$375 = alternative$374.isDefined();
          Object match$388 = scrut$375;
          if (MlsRuntime.same(match$388, true)) {
            scrut$380 = ((hkmc2.syntax.ParseRule) (alternative$374.get())).exprAlt().isDefined();
            Object match$389 = scrut$380;
            if (MlsRuntime.same(match$389, true)) {
              this.parser.advance();
              p$376 = kw$368.rightPrecOrMin();
              rhs$377 = this.expr(p$376, lines$365);
              result$378 = this.parser.afterExpr(((hkmc2.syntax.ParseRule) (alternative$374.get())), rhs$377, p$376, lines$365);
              scrut$379 = result$378.isDefined();
              Object match$390 = scrut$379;
              if (MlsRuntime.same(match$390, true)) {
                tmp$382 = ((scala.Function1) (result$378.get())).apply(lhs$363);
                return this.climb(((hkmc2.syntax.Tree) (tmp$382)), prec$364, lines$365, spaces$366);
              }
              else {
                return this.parser.errExpr();
              }
            }
            else {
              return this.parser.specialContinuation(lhs$363, prec$364, lines$365, spaces$366);
            }
          }
          else {
            return this.parser.specialContinuation(lhs$363, prec$364, lines$365, spaces$366);
          }
        }
        else {
          return lhs$363;
        }
      }
    }
    public hkmc2.syntax.Tree operator(hkmc2.syntax.Tree lhs$391, Integer prec$392, Boolean lines$393, Boolean spaces$394, scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$395, String name$396) {
      scala.Tuple2 powers$397 = null;
      Boolean scrut$398 = null;
      scala.collection.immutable.List next$399 = null;
      hkmc2.syntax.Tree binary$400 = null;
      scala.collection.immutable.List tmp$401 = null;
      hkmc2.syntax.Tree tmp$402 = null;
      hkmc2.syntax.Tree.Ident tmp$403 = null;
      scala.collection.immutable.List tmp$404 = null;
      Object match$405 = name$396;
      if (MlsRuntime.same(match$405, "::")) {
        return this.parser.specialContinuation(lhs$391, prec$392, lines$393, spaces$394);
      }
      else if (MlsRuntime.same(match$405, "!")) {
        return this.parser.specialContinuation(lhs$391, prec$392, lines$393, spaces$394);
      }
      else if (MlsRuntime.same(match$405, "?")) {
        return this.parser.specialContinuation(lhs$391, prec$392, lines$393, spaces$394);
      }
      else if (MlsRuntime.same(match$405, "?:")) {
        return this.parser.specialContinuation(lhs$391, prec$392, lines$393, spaces$394);
      }
      else {
        powers$397 = hkmc2.syntax.Parser.opPrec(name$396);
        scrut$398 = (((Number) (powers$397._1())).doubleValue() > prec$392);
        Object match$406 = scrut$398;
        if (MlsRuntime.same(match$406, true)) {
          Object inlinedVal$407 = null;
          Object inlinedVal$408 = null;
          hkmc2.syntax.BRACKETS group$409 = null;
          hkmc2.syntax.BracketKind scrut$410 = null;
          Boolean scrut$411 = null;
          Boolean scrut$412 = null;
          this.parser.advance();
          tmp$401 = this.parser.skipSpaces();
          scrut$412 = tmp$401.isEmpty();
          Object match$413 = scrut$412;
          if (MlsRuntime.same(match$413, true)) {
            inlinedVal$407 = null;
          }
          else {
            inlinedVal$407 = ((scala.Tuple2) (tmp$401.head()))._1();
          }
          Object match$414 = inlinedVal$407;
          if (match$414 instanceof hkmc2.syntax.COMMA$) {
            this.parser.advance();
          }
          else if (match$414 instanceof hkmc2.syntax.NEWLINE$) {
            this.parser.advance();
          }
          else {
            Object match$415 = false;
            if (MlsRuntime.same(match$415, true)) {
              this.parser.advance();
            }
            else {
            }
          }
          next$399 = this.parser.skipSpaces();
          scrut$411 = next$399.isEmpty();
          Object match$416 = scrut$411;
          if (MlsRuntime.same(match$416, true)) {
            inlinedVal$408 = null;
          }
          else {
            inlinedVal$408 = ((scala.Tuple2) (next$399.head()))._1();
          }
          Object match$417 = inlinedVal$408;
          if (match$417 instanceof hkmc2.syntax.BRACKETS) {
            group$409 = ((hkmc2.syntax.BRACKETS) (inlinedVal$408));
            scrut$410 = group$409.k();
            Object match$418 = scrut$410;
            if (match$418 instanceof hkmc2.syntax.BracketKind.Indent$) {
              this.parser.advance();
              tmp$402 = this.parser.operatorBlock(next$399);
            }
            else if (match$418 instanceof hkmc2.syntax.BracketKind.Curly$) {
              this.parser.advance();
              tmp$402 = this.parser.operatorBlock(next$399);
            }
            else {
              tmp$402 = this.expr(((Integer) (powers$397._2())), lines$393);
            }
          }
          else {
            tmp$402 = this.expr(((Integer) (powers$397._2())), lines$393);
          }
          tmp$403 = this.ident(name$396, input$395);
          tmp$404 = this.parser.operatorArgs(tmp$402);
          binary$400 = hkmc2.syntax.Tree.OpApp.apply(lhs$391, tmp$403, tmp$404);
          return this.climb(binary$400, prec$392, lines$393, spaces$394);
        }
        else {
          return lhs$391;
        }
      }
    }
  }
  public static void $init() {}
  public static final Object $result = $entry();
  private static Object $entry() {
    Object Descent$419 = null;
    Object separator$420 = null;
    Object token$421 = null;
    Object bindingPower$422 = null;
    Object isBlock$423 = null;
    return MlsRuntime.Unit.INSTANCE;
  }
}
